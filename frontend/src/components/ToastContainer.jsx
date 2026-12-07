import { BellRing, CheckCircle2, AlertCircle, X } from 'lucide-react'

const TOAST_STYLES = {
  sse: 'border-teal-300 bg-teal-50 text-teal-950 shadow-teal-900/10',
  success: 'border-emerald-300 bg-emerald-50 text-emerald-950 shadow-emerald-900/10',
  error: 'border-rose-300 bg-rose-50 text-rose-950 shadow-rose-900/10',
}

export default function ToastContainer({ toasts, onDismiss }) {
  if (toasts.length === 0) return null

  return (
    <div className="fixed bottom-4 right-4 z-50 flex w-full max-w-sm flex-col gap-2 px-4 sm:px-0">
      {toasts.map((toast) => {
        const style = TOAST_STYLES[toast.type] || TOAST_STYLES.success
        return (
          <div
            key={toast.id}
            className={`flex items-start gap-3 rounded-xl border p-3.5 shadow-lg transition-all ${style}`}
          >
            <div className="mt-0.5 shrink-0">
              {toast.type === 'sse' && <BellRing className="h-5 w-5 text-teal-600" />}
              {toast.type === 'success' && <CheckCircle2 className="h-5 w-5 text-emerald-600" />}
              {toast.type === 'error' && <AlertCircle className="h-5 w-5 text-rose-600" />}
            </div>
            <div className="min-w-0 flex-1">
              {toast.title && <p className="text-xs font-bold uppercase tracking-wide opacity-80">{toast.title}</p>}
              <p className="text-sm font-medium">{toast.message}</p>
            </div>
            <button
              onClick={() => onDismiss(toast.id)}
              className="shrink-0 rounded-md p-1 opacity-60 hover:opacity-100 cursor-pointer"
              aria-label="Dismiss"
            >
              <X className="h-4 w-4" />
            </button>
          </div>
        )
      })}
    </div>
  )
}
