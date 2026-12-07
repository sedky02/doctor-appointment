import { Bell, RefreshCw } from 'lucide-react'
import { formatDateTime } from '../utils/format'

export default function NotificationPanel({
  title = 'Live Notifications',
  notifications,
  sseStatus,
  loading,
  onRefresh,
  showRecipient = false,
}) {
  return (
    <section className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
      <div className="mb-4 flex items-center justify-between gap-2">
        <div className="flex items-center gap-2">
          <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-teal-50 text-teal-700">
            <Bell className="h-4 w-4" />
          </div>
          <div>
            <h2 className="text-base font-semibold text-slate-900">{title}</h2>
            <p className="text-xs text-slate-500">
              RabbitMQ → notification-service ({sseStatus === 'connected' ? 'streaming live' : sseStatus})
            </p>
          </div>
        </div>

        <div className="flex items-center gap-2">
          <span className="rounded-full bg-slate-100 px-2.5 py-0.5 text-xs font-semibold text-slate-700">
            {notifications.length}
          </span>
          {onRefresh && (
            <button
              onClick={onRefresh}
              disabled={loading}
              className="rounded-lg border border-slate-200 p-1.5 text-slate-600 transition hover:bg-slate-100 disabled:opacity-50 cursor-pointer"
              title="Refresh notifications"
            >
              <RefreshCw className={`h-4 w-4 ${loading ? 'animate-spin' : ''}`} />
            </button>
          )}
        </div>
      </div>

      {notifications.length === 0 ? (
        <div className="rounded-xl border border-dashed border-slate-200 bg-slate-50/70 p-6 text-center text-sm text-slate-500">
          No notifications yet. Book an appointment to see a real-time RabbitMQ + SSE notification!
        </div>
      ) : (
        <ul className="max-h-96 space-y-2.5 overflow-y-auto pr-1">
          {notifications.map((n) => (
            <li
              key={n.id}
              className="rounded-xl border border-slate-100 bg-slate-50/80 p-3 transition hover:border-teal-200 hover:bg-teal-50/30"
            >
              <div className="flex items-start justify-between gap-2">
                <p className="text-sm font-medium text-slate-800">{n.message}</p>
                {showRecipient && (
                  <span className="shrink-0 rounded-md bg-slate-200/80 px-2 py-0.5 text-xs font-medium text-slate-700">
                    @{n.recipient}
                  </span>
                )}
              </div>
              <p className="mt-1 text-xs text-slate-500">{formatDateTime(n.createdAt)}</p>
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}
