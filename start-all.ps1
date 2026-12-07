param(
    [switch]$Build
)

$ErrorActionPreference = 'Stop'
$Root = $PSScriptRoot
$JavaExe = 'C:\Program Files\Java\jdk-23\bin\java.exe'

$Services = @(
    'discovery-server',
    'auth-service',
    'doctor-service',
    'appointment-service',
    'notification-service',
    'api-gateway'
)

if (-not (Test-Path $JavaExe)) {
    Write-Error "Java not found at: $JavaExe"
    exit 1
}

# Build any missing JARs, or all JARs when -Build is passed
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-23'
foreach ($svc in $Services) {
    $jarPath = Join-Path $Root "$svc\target\$svc-1.0.0.jar"
    if ($Build -or -not (Test-Path $jarPath)) {
        Write-Host "[BUILD] Packaging $svc..." -ForegroundColor Cyan
        Push-Location (Join-Path $Root $svc)
        mvn -o -DskipTests -q package
        $exitCode = $LASTEXITCODE
        Pop-Location
        if ($exitCode -ne 0) {
            Write-Error "Maven build failed for $svc (exit code $exitCode)."
            exit $exitCode
        }
    }
}

# 1. Start RabbitMQ
Write-Host '[1/5] Starting RabbitMQ (docker compose up -d)...' -ForegroundColor Cyan
Push-Location $Root
docker compose up -d
Pop-Location

function Start-Tab {
    param(
        [string]$Title,
        [string]$WorkDir,
        [string]$Cmd
    )
    $encoded = [Convert]::ToBase64String([Text.Encoding]::Unicode.GetBytes($Cmd))
    Start-Process wt.exe -ArgumentList @(
        '-w', '0', 'nt',
        '--title', $Title,
        '-d', $WorkDir,
        'powershell.exe', '-NoExit', '-NoProfile', '-EncodedCommand', $encoded
    ) | Out-Null
}

# 2. Start discovery-server first and wait for Eureka
Write-Host '[2/5] Starting discovery-server...' -ForegroundColor Cyan
Start-Tab -Title 'discovery-server' -WorkDir (Join-Path $Root 'discovery-server') -Cmd "& '$JavaExe' -Xmx256m -jar target\discovery-server-1.0.0.jar"

Write-Host '      Waiting for Eureka (http://localhost:8761)...' -ForegroundColor Yellow
$eurekaReady = $false
for ($i = 0; $i -lt 45; $i++) {
    try {
        $null = Invoke-RestMethod -Uri 'http://localhost:8761/eureka/apps' -Headers @{ Accept = 'application/json' } -TimeoutSec 2
        $eurekaReady = $true
        break
    } catch {
        Start-Sleep -Seconds 2
    }
}
if (-not $eurekaReady) {
    Write-Warning 'Eureka did not respond within 90s; continuing anyway.'
} else {
    Write-Host '      Eureka is UP!' -ForegroundColor Green
}

# 3. Start the remaining 5 microservices
Write-Host '[3/5] Starting auth, doctor, appointment, notification, and api-gateway...' -ForegroundColor Cyan
foreach ($svc in $Services | Where-Object { $_ -ne 'discovery-server' }) {
    Start-Tab -Title $svc -WorkDir (Join-Path $Root $svc) -Cmd "& '$JavaExe' -Xmx256m -jar target\$svc-1.0.0.jar"
    Start-Sleep -Milliseconds 400
}

# 4. Wait for all 5 services to register in Eureka
Write-Host '[4/5] Waiting for all 5 services to register as UP in Eureka...' -ForegroundColor Yellow
$expected = @('AUTH-SERVICE', 'DOCTOR-SERVICE', 'APPOINTMENT-SERVICE', 'NOTIFICATION-SERVICE', 'API-GATEWAY')
for ($i = 0; $i -lt 45; $i++) {
    try {
        $apps = (Invoke-RestMethod -Uri 'http://localhost:8761/eureka/apps' -Headers @{ Accept = 'application/json' } -TimeoutSec 2).applications.application
        $upNames = @($apps | Where-Object { $_.instance.status -contains 'UP' } | ForEach-Object { $_.name })
        $missing = @($expected | Where-Object { $_ -notin $upNames })
        if ($missing.Count -eq 0) {
            Write-Host '      All 5 services are UP in Eureka!' -ForegroundColor Green
            break
        }
    } catch {
        # Ignore transient polling errors
    }
    Start-Sleep -Seconds 2
}

# 5. Start frontend and open browser
Write-Host '[5/5] Starting frontend (http://localhost:5173)...' -ForegroundColor Cyan
Start-Tab -Title 'frontend' -WorkDir (Join-Path $Root 'frontend') -Cmd 'npm run dev'
Start-Sleep -Seconds 3
Start-Process 'http://localhost:5173'

Write-Host "`nAll services launched! Use .\stop-all.ps1 to stop everything." -ForegroundColor Green
