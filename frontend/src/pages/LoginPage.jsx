import { useState } from 'react'
import { Activity, ShieldCheck, Stethoscope, User, Sparkles } from 'lucide-react'
import { api, ApiError } from '../api/client'

export default function LoginPage({ onLoginSuccess, onNotify }) {
  const [mode, setMode] = useState('login') // 'login' | 'register'
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setLoading(true)
    try {
      if (mode === 'register') {
        await api.registerPatient(username.trim(), password)
        onNotify({ type: 'success', title: 'Registered', message: `Patient account "${username.trim()}" created. Logging in...` })
      }
      const auth = await api.login(username.trim(), password)
      onLoginSuccess(auth)
    } catch (err) {
      setError(err.message || 'Authentication failed')
    } finally {
      setLoading(false)
    }
  }

  async function quickLogin(demoUser, demoPass, { autoRegisterPatient = false } = {}) {
    setError('')
    setUsername(demoUser)
    setPassword(demoPass)
    setLoading(true)
    try {
      try {
        const auth = await api.login(demoUser, demoPass)
        onLoginSuccess(auth)
      } catch (err) {
        if (autoRegisterPatient && err instanceof ApiError && err.status === 401) {
          await api.registerPatient(demoUser, demoPass)
          const auth = await api.login(demoUser, demoPass)
          onNotify({ type: 'success', title: 'Demo Patient Ready', message: `Created & logged in as "${demoUser}".` })
          onLoginSuccess(auth)
        } else {
          throw err
        }
      }
    } catch (err) {
      setError(err.message || 'Quick login failed')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="flex min-h-screen flex-col items-center justify-center bg-gradient-to-br from-slate-50 via-teal-50/40 to-sky-50 px-4 py-10">
      <div className="w-full max-w-md space-y-6">
        {/* Brand Header */}
        <div className="text-center">
          <div className="mx-auto mb-3 flex h-14 w-14 items-center justify-center rounded-2xl bg-teal-600 text-white shadow-md shadow-teal-600/20">
            <Activity className="h-7 w-7" />
          </div>
          <h1 className="text-2xl font-bold tracking-tight text-slate-900">MedBook Clinic Portal</h1>
          <p className="mt-1 text-sm text-slate-600">
            Doctor Appointment Microservices · Spring Cloud + RabbitMQ + WebFlux
          </p>
        </div>

        {/* Auth Card */}
        <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
          <div className="mb-5 grid grid-cols-2 rounded-xl bg-slate-100 p-1">
            <button
              type="button"
              onClick={() => {
                setMode('login')
                setError('')
              }}
              className={`rounded-lg py-2 text-sm font-semibold transition cursor-pointer ${
                mode === 'login' ? 'bg-white text-slate-900 shadow-xs' : 'text-slate-600 hover:text-slate-900'
              }`}
            >
              Sign In
            </button>
            <button
              type="button"
              onClick={() => {
                setMode('register')
                setError('')
              }}
              className={`rounded-lg py-2 text-sm font-semibold transition cursor-pointer ${
                mode === 'register' ? 'bg-white text-slate-900 shadow-xs' : 'text-slate-600 hover:text-slate-900'
              }`}
            >
              Register Patient
            </button>
          </div>

          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <label className="mb-1.5 block text-sm font-medium text-slate-700">Username</label>
              <input
                type="text"
                required
                minLength={3}
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                placeholder="e.g. aymen or dr.sami"
                className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm outline-none transition focus:border-teal-500 focus:ring-2 focus:ring-teal-500/20"
              />
            </div>

            <div>
              <label className="mb-1.5 block text-sm font-medium text-slate-700">Password</label>
              <input
                type="password"
                required
                minLength={6}
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="Min. 6 characters"
                className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm outline-none transition focus:border-teal-500 focus:ring-2 focus:ring-teal-500/20"
              />
            </div>

            {error && (
              <div className="rounded-xl border border-rose-200 bg-rose-50 px-3.5 py-2.5 text-sm text-rose-700">
                {error}
              </div>
            )}

            <button
              type="submit"
              disabled={loading}
              className="w-full rounded-xl bg-teal-600 py-2.5 text-sm font-semibold text-white shadow-sm transition hover:bg-teal-700 disabled:opacity-60 cursor-pointer"
            >
              {loading ? 'Please wait...' : mode === 'login' ? 'Sign In' : 'Create Patient Account & Sign In'}
            </button>
          </form>
        </div>

        {/* Demo Quick-Login Bar */}
        <div className="rounded-2xl border border-slate-200 bg-white/90 p-5 shadow-sm">
          <div className="mb-3 flex items-center gap-2 text-xs font-semibold uppercase tracking-wider text-slate-500">
            <Sparkles className="h-3.5 w-3.5 text-teal-600" />
            <span>Demo Quick-Login (One Click)</span>
          </div>
          <div className="grid grid-cols-2 gap-2.5">
            <button
              type="button"
              disabled={loading}
              onClick={() => quickLogin('aymen', 'secret1', { autoRegisterPatient: true })}
              className="flex items-center gap-2 rounded-xl border border-sky-200 bg-sky-50/70 px-3 py-2 text-left text-xs font-medium text-sky-900 transition hover:bg-sky-100 disabled:opacity-50 cursor-pointer"
            >
              <User className="h-4 w-4 shrink-0 text-sky-600" />
              <div>
                <div className="font-semibold">Patient (aymen)</div>
                <div className="text-[11px] text-sky-700">Auto-register if new</div>
              </div>
            </button>

            <button
              type="button"
              disabled={loading}
              onClick={() => quickLogin('dr.sami', 'doctor123')}
              className="flex items-center gap-2 rounded-xl border border-emerald-200 bg-emerald-50/70 px-3 py-2 text-left text-xs font-medium text-emerald-900 transition hover:bg-emerald-100 disabled:opacity-50 cursor-pointer"
            >
              <Stethoscope className="h-4 w-4 shrink-0 text-emerald-600" />
              <div>
                <div className="font-semibold">Dr. Sami</div>
                <div className="text-[11px] text-emerald-700">ROLE_DOCTOR</div>
              </div>
            </button>

            <button
              type="button"
              disabled={loading}
              onClick={() => quickLogin('dr.leila', 'doctor123')}
              className="flex items-center gap-2 rounded-xl border border-emerald-200 bg-emerald-50/70 px-3 py-2 text-left text-xs font-medium text-emerald-900 transition hover:bg-emerald-100 disabled:opacity-50 cursor-pointer"
            >
              <Stethoscope className="h-4 w-4 shrink-0 text-emerald-600" />
              <div>
                <div className="font-semibold">Dr. Leila</div>
                <div className="text-[11px] text-emerald-700">ROLE_DOCTOR</div>
              </div>
            </button>

            <button
              type="button"
              disabled={loading}
              onClick={() => quickLogin('admin', 'admin123')}
              className="flex items-center gap-2 rounded-xl border border-violet-200 bg-violet-50/70 px-3 py-2 text-left text-xs font-medium text-violet-900 transition hover:bg-violet-100 disabled:opacity-50 cursor-pointer"
            >
              <ShieldCheck className="h-4 w-4 shrink-0 text-violet-600" />
              <div>
                <div className="font-semibold">Admin</div>
                <div className="text-[11px] text-violet-700">ROLE_ADMIN</div>
              </div>
            </button>
          </div>
        </div>
      </div>
    </div>
  )
}
