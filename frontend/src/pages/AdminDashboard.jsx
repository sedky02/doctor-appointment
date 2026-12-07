import { useEffect, useState } from 'react'
import { CalendarPlus, Stethoscope, UserPlus } from 'lucide-react'
import { api } from '../api/client'
import NotificationPanel from '../components/NotificationPanel'
import { formatDateTime, formatTimeOnly, toLocalDateTimeInput } from '../utils/format'

function getDefaultSlotTimes() {
  const start = new Date()
  start.setDate(start.getDate() + 1)
  start.setHours(11, 0, 0, 0)
  const end = new Date(start.getTime() + 30 * 60 * 1000)
  return {
    start: toLocalDateTimeInput(start),
    end: toLocalDateTimeInput(end),
  }
}

export default function AdminDashboard({ notifications, sseStatus, onRefreshNotifications, onNotify }) {
  const [doctors, setDoctors] = useState([])
  const [selectedDoctorId, setSelectedDoctorId] = useState('')
  const [slots, setSlots] = useState([])

  // Unified "Onboard Doctor" form
  const [name, setName] = useState('')
  const [specialty, setSpecialty] = useState('')
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [onboarding, setOnboarding] = useState(false)

  // Add slot form
  const defaults = getDefaultSlotTimes()
  const [startTime, setStartTime] = useState(defaults.start)
  const [endTime, setEndTime] = useState(defaults.end)
  const [creatingSlot, setCreatingSlot] = useState(false)

  async function loadDoctors() {
    try {
      const docs = await api.getDoctors()
      setDoctors(docs)
      if (docs.length > 0 && !selectedDoctorId) {
        setSelectedDoctorId(String(docs[0].id))
      }
    } catch (err) {
      onNotify({ type: 'error', title: 'Error', message: err.message })
    }
  }

  async function loadSlots(docId) {
    if (!docId) return
    try {
      const data = await api.getDoctorSlots(docId)
      setSlots(data)
    } catch (err) {
      onNotify({ type: 'error', title: 'Slots Error', message: err.message })
    }
  }

  useEffect(() => {
    loadDoctors()
  }, [])

  useEffect(() => {
    if (selectedDoctorId) {
      loadSlots(selectedDoctorId)
    }
  }, [selectedDoctorId])

  async function handleOnboardDoctor(e) {
    e.preventDefault()
    setOnboarding(true)
    try {
      // Step 1: Create auth account with ROLE_DOCTOR in auth-service
      await api.registerDoctorAccount(username.trim(), password)
      // Step 2: Create doctor profile in doctor-service
      const created = await api.createDoctor(name.trim(), specialty.trim(), username.trim())
      onNotify({
        type: 'success',
        title: 'Doctor Onboarded',
        message: `${created.name} (${created.specialty}) account & profile created.`,
      })
      setName('')
      setSpecialty('')
      setUsername('')
      setPassword('')
      await loadDoctors()
      setSelectedDoctorId(String(created.id))
    } catch (err) {
      onNotify({ type: 'error', title: 'Onboarding Failed', message: err.message })
    } finally {
      setOnboarding(false)
    }
  }

  async function handleAddSlot(e) {
    e.preventDefault()
    if (!selectedDoctorId) return
    setCreatingSlot(true)
    try {
      const formattedStart = startTime.length === 16 ? `${startTime}:00` : startTime
      const formattedEnd = endTime.length === 16 ? `${endTime}:00` : endTime
      await api.createSlot(selectedDoctorId, formattedStart, formattedEnd)
      onNotify({ type: 'success', title: 'Slot Added', message: 'New availability slot created.' })
      await loadSlots(selectedDoctorId)
    } catch (err) {
      onNotify({ type: 'error', title: 'Slot Error', message: err.message })
    } finally {
      setCreatingSlot(false)
    }
  }

  return (
    <div className="mx-auto max-w-7xl space-y-6 px-4 py-6 sm:px-6">
      <div className="grid gap-6 lg:grid-cols-3">
        {/* Left 2 Columns: Onboard Doctor + Manage Slots */}
        <div className="space-y-6 lg:col-span-2">
          {/* Unified Onboard Doctor Form */}
          <section className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
            <div className="mb-4 flex items-center gap-2">
              <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-violet-50 text-violet-700">
                <UserPlus className="h-4 w-4" />
              </div>
              <div>
                <h2 className="text-base font-semibold text-slate-900">Onboard New Doctor</h2>
                <p className="text-xs text-slate-500">
                  Creates auth account (POST /auth/register-doctor) + profile (POST /doctors)
                </p>
              </div>
            </div>

            <form onSubmit={handleOnboardDoctor} className="grid gap-4 sm:grid-cols-2">
              <div>
                <label className="mb-1 block text-xs font-semibold uppercase text-slate-600">
                  Doctor Name
                </label>
                <input
                  type="text"
                  required
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                  placeholder="Dr. Nadia Ben Ali"
                  className="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm outline-none focus:border-teal-500"
                />
              </div>

              <div>
                <label className="mb-1 block text-xs font-semibold uppercase text-slate-600">
                  Specialty
                </label>
                <input
                  type="text"
                  required
                  value={specialty}
                  onChange={(e) => setSpecialty(e.target.value)}
                  placeholder="Cardiology"
                  className="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm outline-none focus:border-teal-500"
                />
              </div>

              <div>
                <label className="mb-1 block text-xs font-semibold uppercase text-slate-600">
                  Username
                </label>
                <input
                  type="text"
                  required
                  minLength={3}
                  value={username}
                  onChange={(e) => setUsername(e.target.value)}
                  placeholder="dr.nadia"
                  className="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm outline-none focus:border-teal-500"
                />
              </div>

              <div>
                <label className="mb-1 block text-xs font-semibold uppercase text-slate-600">
                  Password
                </label>
                <input
                  type="password"
                  required
                  minLength={6}
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  placeholder="Min. 6 characters"
                  className="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm outline-none focus:border-teal-500"
                />
              </div>

              <div className="sm:col-span-2">
                <button
                  type="submit"
                  disabled={onboarding}
                  className="rounded-xl bg-violet-600 px-5 py-2.5 text-sm font-semibold text-white shadow-sm transition hover:bg-violet-700 disabled:opacity-60 cursor-pointer"
                >
                  {onboarding ? 'Onboarding Doctor...' : 'Onboard Doctor'}
                </button>
              </div>
            </form>
          </section>

          {/* Manage Doctor Slots */}
          <section className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
            <div className="mb-4 flex flex-wrap items-center justify-between gap-3">
              <div className="flex items-center gap-2">
                <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-teal-50 text-teal-700">
                  <Stethoscope className="h-4 w-4" />
                </div>
                <div>
                  <h2 className="text-base font-semibold text-slate-900">Manage Doctor Slots</h2>
                  <p className="text-xs text-slate-500">View and add slots for any doctor</p>
                </div>
              </div>

              <select
                value={selectedDoctorId}
                onChange={(e) => setSelectedDoctorId(e.target.value)}
                className="rounded-xl border border-slate-300 bg-white px-3 py-2 text-sm text-slate-800 outline-none focus:border-teal-500"
              >
                {doctors.map((d) => (
                  <option key={d.id} value={d.id}>
                    {d.name} — {d.specialty}
                  </option>
                ))}
              </select>
            </div>

            <form onSubmit={handleAddSlot} className="mb-5 grid gap-3 sm:grid-cols-3 sm:items-end">
              <div>
                <label className="mb-1 block text-xs font-semibold uppercase text-slate-600">
                  Start Time
                </label>
                <input
                  type="datetime-local"
                  required
                  value={startTime}
                  onChange={(e) => setStartTime(e.target.value)}
                  className="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm outline-none focus:border-teal-500"
                />
              </div>

              <div>
                <label className="mb-1 block text-xs font-semibold uppercase text-slate-600">
                  End Time
                </label>
                <input
                  type="datetime-local"
                  required
                  value={endTime}
                  onChange={(e) => setEndTime(e.target.value)}
                  className="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm outline-none focus:border-teal-500"
                />
              </div>

              <button
                type="submit"
                disabled={creatingSlot || !selectedDoctorId}
                className="inline-flex items-center justify-center gap-1.5 rounded-xl bg-teal-600 px-4 py-2 text-sm font-semibold text-white transition hover:bg-teal-700 disabled:opacity-60 cursor-pointer"
              >
                <CalendarPlus className="h-4 w-4" />
                <span>{creatingSlot ? 'Adding...' : 'Add Slot'}</span>
              </button>
            </form>

            <div className="grid gap-2.5 sm:grid-cols-2 md:grid-cols-3">
              {slots.map((slot) => (
                <div key={slot.id} className="rounded-xl border border-slate-200 bg-slate-50/70 p-3">
                  <div className="flex items-center justify-between">
                    <span
                      className={`rounded-full px-2 py-0.5 text-[11px] font-semibold ${
                        slot.status === 'FREE'
                          ? 'bg-emerald-100 text-emerald-800'
                          : 'bg-slate-200 text-slate-700'
                      }`}
                    >
                      {slot.status}
                    </span>
                    <span className="font-mono text-xs text-slate-400">#{slot.id}</span>
                  </div>
                  <p className="mt-2 text-sm font-medium text-slate-800">
                    {formatDateTime(slot.startTime)}
                  </p>
                  <p className="text-xs text-slate-500">until {formatTimeOnly(slot.endTime)}</p>
                </div>
              ))}
            </div>
          </section>
        </div>

        {/* All System Notifications (Admin Audit) */}
        <NotificationPanel
          title="All System Notifications"
          notifications={notifications}
          sseStatus={sseStatus}
          onRefresh={onRefreshNotifications}
          showRecipient
        />
      </div>
    </div>
  )
}
