$ErrorActionPreference = 'SilentlyContinue'
$Root = $PSScriptRoot

Write-Host 'Stopping all microservices...' -ForegroundColor Cyan
$javaProcs = Get-CimInstance Win32_Process -Filter "Name='java.exe'" | Where-Object {
    $_.CommandLine -match 'target\\(discovery-server|auth-service|doctor-service|appointment-service|notification-service|api-gateway)-1\.0\.0\.jar'
}
foreach ($proc in $javaProcs) {
    Write-Host "  Stopping PID $($proc.ProcessId) ($($proc.CommandLine -replace '.*target\\', ''))"
    Stop-Process -Id $proc.ProcessId -Force
}

Write-Host 'Stopping frontend (port 5173)...' -ForegroundColor Cyan
$viteConns = Get-NetTCPConnection -LocalPort 5173 -State Listen
foreach ($conn in $viteConns) {
    Write-Host "  Stopping frontend PID $($conn.OwningProcess)"
    Stop-Process -Id $conn.OwningProcess -Force
}

Write-Host 'Stopping RabbitMQ (docker compose down)...' -ForegroundColor Cyan
Push-Location $Root
docker compose down
Pop-Location

Write-Host 'All services stopped.' -ForegroundColor Green
