import { useEffect, useState } from 'react'
import { CalendarPlus, Clock, Stethoscope } from 'lucide-react'
import { api } from '../api/client'
import NotificationPanel from '../components/NotificationPanel'
import { formatDateTime, formatTimeOnly, toLocalDateTimeInput } from '../utils/format'

function getDefaultSlotTimes() {
  const start = new Date()
  start.setDate(start.getDate() + 1)
  start.setHours(10, 0, 0, 0)
  const end = new Date(start.getTime() + 30 * 60 * 1000)
  return {
    start: toLocalDateTimeInput(start),
    end: toLocalDateTimeInput(end),
  }
}

export default function DoctorDashboard({ auth, notifications, sseStatus, onRefreshNotifications, onNotify }) {
  const [doctors, setDoctors] = useState([])
  const [activeDoctor, setActiveDoctor] = useState(null)
  const [slots, setSlots] = useState([])
  const [loadingSlots, setLoadingSlots] = useState(false)

  const defaults = getDefaultSlotTimes()
  const [startTime, setStartTime] = useState(defaults.start)
  const [endTime, setEndTime] = useState(defaults.end)
  const [creating, setCreating] = useState(false)

  useEffect(() => {
    api
      .getDoctors()
      .then((docs) => {
        setDoctors(docs)
        const matched = docs.find((d) => d.username === auth.username) || docs[0] || null
        setActiveDoctor(matched)
      })
      .catch((err) => onNotify({ type: 'error', title: 'Error', message: err.message }))
  }, [auth.username])

  async function loadSlots(doctorId) {
    if (!doctorId) return
    setLoadingSlots(true)
    try {
      const data = await api.getDoctorSlots(doctorId)
      setSlots(data)
    } catch (err) {
      onNotify({ type: 'error', title: 'Slots Error', message: err.message })
    } finally {
      setLoadingSlots(false)
    }
  }

  useEffect(() => {
    if (activeDoctor) {
      loadSlots(activeDoctor.id)
    }
  }, [activeDoctor])

  async function handleCreateSlot(e) {
    e.preventDefault()
    if (!activeDoctor) return
    setCreating(true)
    try {
      const formattedStart = startTime.length === 16 ? `${startTime}:00` : startTime
      const formattedEnd = endTime.length === 16 ? `${endTime}:00` : endTime
      await api.createSlot(activeDoctor.id, formattedStart, formattedEnd)
      onNotify({
        type: 'success',
        title: 'Slot Created',
        message: `Added availability slot for ${activeDoctor.name}.`,
      })
      await loadSlots(activeDoctor.id)
    } catch (err) {
      onNotify({ type: 'error', title: 'Create Slot Failed', message: err.message })
    } finally {
      setCreating(false)
    }
  }

  return (
    <div className="mx-auto max-w-7xl space-y-6 px-4 py-6 sm:px-6">
      <div className="grid gap-6 lg:grid-cols-3">
        {/* Doctor Schedule & Create Slot (2 cols) */}
        <div className="space-y-6 lg:col-span-2">
          {/* Doctor Header & Selector */}
          <section className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
            <div className="flex flex-wrap items-center justify-between gap-4">
              <div className="flex items-center gap-3">
                <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-emerald-50 text-emerald-700">
                  <Stethoscope className="h-5 w-5" />
                </div>
                <div>
                  <h2 className="text-base font-semibold text-slate-900">
                    {activeDoctor ? activeDoctor.name : 'Doctor Workspace'}
                  </h2>
                  <p className="text-xs text-slate-500">
                    {activeDoctor
                      ? `${activeDoctor.specialty} · @${activeDoctor.username}`
                      : 'Select a doctor profile'}
                  </p>
                </div>
              </div>

              {doctors.length > 1 && (
                <select
                  value={activeDoctor?.id ?? ''}
                  onChange={(e) => {
                    const doc = doctors.find((d) => String(d.id) === e.target.value)
                    setActiveDoctor(doc || null)
                  }}
                  className="rounded-xl border border-slate-300 bg-white px-3 py-2 text-sm text-slate-800 outline-none focus:border-teal-500"
                >
                  {doctors.map((d) => (
                    <option key={d.id} value={d.id}>
                      {d.name} ({d.specialty})
                    </option>
                  ))}
                </select>
              )}
            </div>
          </section>

          {/* Create Slot Form */}
          <section className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
            <div className="mb-4 flex items-center gap-2">
              <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-teal-50 text-teal-700">
                <CalendarPlus className="h-4 w-4" />
              </div>
              <div>
                <h3 className="text-base font-semibold text-slate-900">Add Availability Slot</h3>
                <p className="text-xs text-slate-500">Start time must be in the future</p>
              </div>
            </div>

            <form onSubmit={handleCreateSlot} className="grid gap-4 sm:grid-cols-3 sm:items-end">
              <div>
                <label className="mb-1.5 block text-xs font-semibold uppercase text-slate-600">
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
                <label className="mb-1.5 block text-xs font-semibold uppercase text-slate-600">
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
                disabled={creating || !activeDoctor}
                className="rounded-xl bg-teal-600 px-4 py-2.5 text-sm font-semibold text-white shadow-sm transition hover:bg-teal-700 disabled:opacity-60 cursor-pointer"
              >
                {creating ? 'Creating...' : 'Create Slot'}
              </button>
            </form>
          </section>

          {/* Slots List */}
          <section className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
            <h3 className="mb-4 text-base font-semibold text-slate-900">
              Schedule Slots ({slots.length})
            </h3>

            {loadingSlots ? (
              <p className="py-6 text-center text-sm text-slate-500">Loading schedule...</p>
            ) : slots.length === 0 ? (
              <p className="py-6 text-center text-sm text-slate-500">No slots created yet.</p>
            ) : (
              <div className="grid gap-3 sm:grid-cols-2 md:grid-cols-3">
                {slots.map((slot) => {
                  const isFree = slot.status === 'FREE'
                  return (
                    <div
                      key={slot.id}
                      className="rounded-xl border border-slate-200 bg-slate-50/60 p-3.5"
                    >
                      <div className="flex items-center justify-between">
                        <span
                          className={`rounded-full px-2.5 py-0.5 text-xs font-semibold ${
                            isFree
                              ? 'bg-emerald-100 text-emerald-800'
                              : 'bg-amber-100 text-amber-800'
                          }`}
                        >
                          {slot.status}
                        </span>
                        <span className="font-mono text-xs text-slate-400">#{slot.id}</span>
                      </div>
                      <div className="mt-2.5 flex items-center gap-1.5 text-sm font-medium text-slate-800">
                        <Clock className="h-3.5 w-3.5 text-slate-400" />
                        <span>{formatDateTime(slot.startTime)}</span>
                      </div>
                      <p className="mt-0.5 pl-5 text-xs text-slate-500">
                        until {formatTimeOnly(slot.endTime)}
                      </p>
                    </div>
                  )
                })}
              </div>
            )}
          </section>
        </div>

        {/* Live Notifications (1 col) */}
        <NotificationPanel
          notifications={notifications}
          sseStatus={sseStatus}
          onRefresh={onRefreshNotifications}
        />
      </div>
    </div>
  )
}
