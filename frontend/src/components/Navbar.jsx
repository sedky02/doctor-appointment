import { Activity, LogOut, Radio } from 'lucide-react'

const ROLE_STYLES = {
  PATIENT: 'bg-sky-100 text-sky-800 border-sky-200',
  DOCTOR: 'bg-emerald-100 text-emerald-800 border-emerald-200',
  ADMIN: 'bg-violet-100 text-violet-800 border-violet-200',
}

const SSE_STYLES = {
  connected: {
    dot: 'bg-emerald-500 animate-pulse',
    text: 'text-emerald-700 bg-emerald-50 border-emerald-200',
    label: 'SSE Live',
  },
  connecting: {
    dot: 'bg-amber-500 animate-pulse',
    text: 'text-amber-700 bg-amber-50 border-amber-200',
    label: 'SSE Connecting',
  },
  disconnected: {
    dot: 'bg-slate-400',
    text: 'text-slate-600 bg-slate-100 border-slate-200',
    label: 'SSE Offline',
  },
}

export default function Navbar({ auth, sseStatus, onLogout }) {
  const sse = SSE_STYLES[sseStatus] || SSE_STYLES.disconnected
  const roleBadge = ROLE_STYLES[auth.role] || 'bg-slate-100 text-slate-800 border-slate-200'

  return (
    <header className="sticky top-0 z-30 border-b border-slate-200 bg-white/95 backdrop-blur">
      <div className="mx-auto flex max-w-7xl items-center justify-between px-4 py-3 sm:px-6">
        <div className="flex items-center gap-3">
          <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-teal-600 text-white shadow-sm">
            <Activity className="h-5 w-5" />
          </div>
          <div>
            <h1 className="text-lg font-bold tracking-tight text-slate-900">MedBook</h1>
            <p className="text-xs text-slate-500">Microservices Clinic Portal · Gateway :8888</p>
          </div>
        </div>

        <div className="flex items-center gap-3">
          <div
            className={`hidden sm:flex items-center gap-2 rounded-full border px-3 py-1 text-xs font-medium ${sse.text}`}
            title="Real-time WebFlux SSE connection to notification-service"
          >
            <Radio className="h-3.5 w-3.5" />
            <span className={`h-2 w-2 rounded-full ${sse.dot}`} />
            <span>{sse.label}</span>
          </div>

          <div className="flex items-center gap-2 rounded-full border border-slate-200 bg-slate-50 px-3 py-1">
            <span className="text-sm font-medium text-slate-800">{auth.username}</span>
            <span className={`rounded-full border px-2 py-0.5 text-[11px] font-semibold ${roleBadge}`}>
              {auth.role}
            </span>
          </div>

          <button
            onClick={onLogout}
            className="inline-flex items-center gap-1.5 rounded-lg border border-slate-200 bg-white px-3 py-1.5 text-sm font-medium text-slate-700 transition hover:bg-slate-100 hover:text-slate-900 cursor-pointer"
          >
            <LogOut className="h-4 w-4" />
            <span className="hidden sm:inline">Logout</span>
          </button>
        </div>
      </div>
    </header>
  )
}
