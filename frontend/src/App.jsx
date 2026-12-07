import { useCallback, useEffect, useState } from 'react'
import { api, getStoredAuth, setStoredAuth } from './api/client'
import { subscribeNotificationStream } from './api/sse'
import Navbar from './components/Navbar'
import ToastContainer from './components/ToastContainer'
import LoginPage from './pages/LoginPage'
import PatientDashboard from './pages/PatientDashboard'
import DoctorDashboard from './pages/DoctorDashboard'
import AdminDashboard from './pages/AdminDashboard'

export default function App() {
  const [auth, setAuth] = useState(() => getStoredAuth())
  const [notifications, setNotifications] = useState([])
  const [sseStatus, setSseStatus] = useState('disconnected')
  const [toasts, setToasts] = useState([])

  const pushToast = useCallback(({ type = 'success', title, message }) => {
    const id = `${Date.now()}-${Math.random().toString(36).slice(2, 7)}`
    setToasts((prev) => [...prev, { id, type, title, message }])
    setTimeout(() => {
      setToasts((prev) => prev.filter((t) => t.id !== id))
    }, 5000)
  }, [])

  const dismissToast = useCallback((id) => {
    setToasts((prev) => prev.filter((t) => t.id !== id))
  }, [])

  const refreshNotifications = useCallback(async () => {
    if (!auth) return
    try {
      const data =
        auth.role === 'ADMIN' ? await api.getAllNotifications() : await api.getMyNotifications()
      setNotifications(data)
    } catch {
      // Handled silently if service is still starting
    }
  }, [auth])

  useEffect(() => {
    if (!auth?.token) {
      setNotifications([])
      setSseStatus('disconnected')
      return
    }

    refreshNotifications()

    const unsubscribe = subscribeNotificationStream(auth.token, {
      onStatusChange: setSseStatus,
      onNotification: (incoming) => {
        setNotifications((prev) => {
          if (prev.some((n) => n.id === incoming.id)) return prev
          return [incoming, ...prev]
        })
        pushToast({
          type: 'sse',
          title: 'Real-Time Notification (SSE)',
          message: incoming.message,
        })
      },
    })

    return unsubscribe
  }, [auth?.token, refreshNotifications, pushToast])

  function handleLoginSuccess(nextAuth) {
    setStoredAuth(nextAuth)
    setAuth(nextAuth)
  }

  function handleLogout() {
    setStoredAuth(null)
    setAuth(null)
    setNotifications([])
  }

  if (!auth) {
    return (
      <>
        <LoginPage onLoginSuccess={handleLoginSuccess} onNotify={pushToast} />
        <ToastContainer toasts={toasts} onDismiss={dismissToast} />
      </>
    )
  }

  return (
    <div className="min-h-screen bg-slate-50">
      <Navbar auth={auth} sseStatus={sseStatus} onLogout={handleLogout} />

      <main>
        {auth.role === 'PATIENT' && (
          <PatientDashboard
            notifications={notifications}
            sseStatus={sseStatus}
            onRefreshNotifications={refreshNotifications}
            onNotify={pushToast}
          />
        )}
        {auth.role === 'DOCTOR' && (
          <DoctorDashboard
            auth={auth}
            notifications={notifications}
            sseStatus={sseStatus}
            onRefreshNotifications={refreshNotifications}
            onNotify={pushToast}
          />
        )}
        {auth.role === 'ADMIN' && (
          <AdminDashboard
            notifications={notifications}
            sseStatus={sseStatus}
            onRefreshNotifications={refreshNotifications}
            onNotify={pushToast}
          />
        )}
      </main>

      <ToastContainer toasts={toasts} onDismiss={dismissToast} />
    </div>
  )
}
