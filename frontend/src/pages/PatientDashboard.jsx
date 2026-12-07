import { useEffect, useState } from 'react'
import { Calendar, CalendarCheck2, Clock, Stethoscope } from 'lucide-react'
import { api } from '../api/client'
import NotificationPanel from '../components/NotificationPanel'
import { formatDateTime, formatTimeOnly } from '../utils/format'

export default function PatientDashboard({ notifications, sseStatus, onRefreshNotifications, onNotify }) {
  const [doctors, setDoctors] = useState([])
  const [selectedDoctor, setSelectedDoctor] = useState(null)
  const [slots, setSlots] = useState([])
  const [slotFilter, setSlotFilter] = useState('FREE') // 'FREE' | 'ALL'
  const [appointments, setAppointments] = useState([])
  const [loadingDoctors, setLoadingDoctors] = useState(true)
  const [loadingSlots, setLoadingSlots] = useState(false)
  const [bookingSlotId, setBookingSlotId] = useState(null)

  async function loadInitial() {
    setLoadingDoctors(true)
    try {
      const [docs, appts] = await Promise.all([api.getDoctors(), api.getMyAppointments()])
      setDoctors(docs)
      setAppointments(appts)
      if (docs.length > 0 && !selectedDoctor) {
        setSelectedDoctor(docs[0])
      }
    } catch (err) {
      onNotify({ type: 'error', title: 'Load Error', message: err.message })
    } finally {
      setLoadingDoctors(false)
    }
  }

  async function loadSlots(doctorId, filter) {
    if (!doctorId) return
    setLoadingSlots(true)
    try {
      const data = await api.getDoctorSlots(doctorId, filter === 'FREE' ? 'FREE' : undefined)
      setSlots(data)
    } catch (err) {
      onNotify({ type: 'error', title: 'Slots Error', message: err.message })
    } finally {
      setLoadingSlots(false)
    }
  }

  useEffect(() => {
    loadInitial()
  }, [])

  useEffect(() => {
    if (selectedDoctor) {
      loadSlots(selectedDoctor.id, slotFilter)
    }
  }, [selectedDoctor, slotFilter])

  async function handleBook(slot) {
    setBookingSlotId(slot.id)
    try {
      await api.bookAppointment(selectedDoctor.id, slot.id)
      onNotify({
        type: 'success',
        title: 'Appointment Booked',
        message: `Booked with ${selectedDoctor.name} at ${formatDateTime(slot.startTime)}.`,
      })
      await Promise.all([
        loadSlots(selectedDoctor.id, slotFilter),
        api.getMyAppointments().then(setAppointments),
      ])
    } catch (err) {
      onNotify({
        type: 'error',
        title: err.status === 409 ? 'Slot Already Booked (409)' : 'Booking Failed',
        message: err.message,
      })
      loadSlots(selectedDoctor.id, slotFilter)
    } finally {
      setBookingSlotId(null)
    }
  }

  return (
    <div className="mx-auto max-w-7xl space-y-6 px-4 py-6 sm:px-6">
      {/* Top Grid: Doctors & Slots + Live Notifications */}
      <div className="grid gap-6 lg:grid-cols-3">
        {/* Doctors & Slots (2 cols) */}
        <section className="lg:col-span-2 rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
          <div className="mb-4 flex flex-wrap items-center justify-between gap-3">
            <div className="flex items-center gap-2">
              <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-sky-50 text-sky-700">
                <Stethoscope className="h-4 w-4" />
              </div>
              <div>
                <h2 className="text-base font-semibold text-slate-900">Find a Doctor & Book a Slot</h2>
                <p className="text-xs text-slate-500">Select a doctor to view available time slots</p>
              </div>
            </div>

            <div className="inline-flex rounded-xl bg-slate-100 p-1 text-xs font-semibold">
              <button
                onClick={() => setSlotFilter('FREE')}
                className={`rounded-lg px-3 py-1.5 transition cursor-pointer ${
                  slotFilter === 'FREE' ? 'bg-white text-slate-900 shadow-xs' : 'text-slate-600'
                }`}
              >
                Free Only
              </button>
              <button
                onClick={() => setSlotFilter('ALL')}
                className={`rounded-lg px-3 py-1.5 transition cursor-pointer ${
                  slotFilter === 'ALL' ? 'bg-white text-slate-900 shadow-xs' : 'text-slate-600'
                }`}
              >
                All Slots
              </button>
            </div>
          </div>

          {loadingDoctors ? (
            <p className="py-8 text-center text-sm text-slate-500">Loading doctors...</p>
          ) : doctors.length === 0 ? (
            <p className="py-8 text-center text-sm text-slate-500">No doctors available yet.</p>
          ) : (
            <div className="grid gap-4 md:grid-cols-5">
              {/* Doctor List */}
              <div className="space-y-2 md:col-span-2">
                {doctors.map((doc) => {
                  const active = selectedDoctor?.id === doc.id
                  return (
                    <button
                      key={doc.id}
                      onClick={() => setSelectedDoctor(doc)}
                      className={`w-full rounded-xl border p-3.5 text-left transition cursor-pointer ${
                        active
                          ? 'border-teal-500 bg-teal-50/70 ring-1 ring-teal-500'
                          : 'border-slate-200 bg-white hover:border-slate-300 hover:bg-slate-50'
                      }`}
                    >
                      <div className="font-semibold text-slate-900">{doc.name}</div>
                      <div className="mt-1 inline-block rounded-md bg-slate-100 px-2 py-0.5 text-xs font-medium text-slate-700">
                        {doc.specialty}
                      </div>
                    </button>
                  )
                })}
              </div>

              {/* Slots for Selected Doctor */}
              <div className="md:col-span-3">
                {selectedDoctor && (
                  <div className="rounded-xl border border-slate-200 bg-slate-50/60 p-4">
                    <h3 className="mb-3 text-sm font-semibold text-slate-800">
                      Slots for {selectedDoctor.name}
                    </h3>

                    {loadingSlots ? (
                      <p className="py-6 text-center text-sm text-slate-500">Loading slots...</p>
                    ) : slots.length === 0 ? (
                      <p className="py-6 text-center text-sm text-slate-500">
                        No {slotFilter === 'FREE' ? 'free ' : ''}slots found.
                      </p>
                    ) : (
                      <div className="grid gap-2.5 sm:grid-cols-2">
                        {slots.map((slot) => {
                          const isFree = slot.status === 'FREE'
                          return (
                            <div
                              key={slot.id}
                              className="flex flex-col justify-between rounded-xl border border-slate-200 bg-white p-3"
                            >
                              <div>
                                <div className="flex items-center justify-between gap-2">
                                  <span
                                    className={`rounded-full px-2 py-0.5 text-[11px] font-semibold ${
                                      isFree
                                        ? 'bg-emerald-100 text-emerald-800'
                                        : 'bg-slate-200 text-slate-700'
                                    }`}
                                  >
                                    {slot.status}
                                  </span>
                                  <span className="text-xs text-slate-400">#{slot.id}</span>
                                </div>
                                <div className="mt-2 flex items-center gap-1.5 text-sm font-medium text-slate-800">
                                  <Clock className="h-3.5 w-3.5 text-slate-400" />
                                  <span>{formatDateTime(slot.startTime)}</span>
                                </div>
                                <p className="mt-0.5 pl-5 text-xs text-slate-500">
                                  until {formatTimeOnly(slot.endTime)}
                                </p>
                              </div>

                              <button
                                disabled={!isFree || bookingSlotId === slot.id}
                                onClick={() => handleBook(slot)}
                                className={`mt-3 w-full rounded-lg py-1.5 text-xs font-semibold transition ${
                                  isFree
                                    ? 'bg-teal-600 text-white hover:bg-teal-700 cursor-pointer disabled:opacity-60'
                                    : 'bg-slate-100 text-slate-400 cursor-not-allowed'
                                }`}
                              >
                                {bookingSlotId === slot.id
                                  ? 'Booking...'
                                  : isFree
                                  ? 'Book Appointment'
                                  : 'Already Booked'}
                              </button>
                            </div>
                          )
                        })}
                      </div>
                    )}
                  </div>
                )}
              </div>
            </div>
          )}
        </section>

        {/* Live Notifications (1 col) */}
        <NotificationPanel
          notifications={notifications}
          sseStatus={sseStatus}
          onRefresh={onRefreshNotifications}
        />
      </div>

      {/* My Appointments */}
      <section className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
        <div className="mb-4 flex items-center gap-2">
          <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-emerald-50 text-emerald-700">
            <CalendarCheck2 className="h-4 w-4" />
          </div>
          <div>
            <h2 className="text-base font-semibold text-slate-900">My Appointments</h2>
            <p className="text-xs text-slate-500">Confirmed bookings from appointment-service</p>
          </div>
        </div>

        {appointments.length === 0 ? (
          <div className="rounded-xl border border-dashed border-slate-200 bg-slate-50/70 p-6 text-center text-sm text-slate-500">
            You have no appointments yet. Pick a free slot above to book one!
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead>
                <tr className="border-b border-slate-200 text-xs uppercase text-slate-500">
                  <th className="py-2.5 pr-4">ID</th>
                  <th className="py-2.5 pr-4">Doctor</th>
                  <th className="py-2.5 pr-4">Date & Time</th>
                  <th className="py-2.5 pr-4">Slot ID</th>
                  <th className="py-2.5">Status</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {appointments.map((appt) => (
                  <tr key={appt.id} className="hover:bg-slate-50/70">
                    <td className="py-3 pr-4 font-mono text-xs text-slate-500">#{appt.id}</td>
                    <td className="py-3 pr-4 font-semibold text-slate-900">{appt.doctorName}</td>
                    <td className="py-3 pr-4 text-slate-700">
                      <span className="inline-flex items-center gap-1.5">
                        <Calendar className="h-3.5 w-3.5 text-slate-400" />
                        {formatDateTime(appt.startTime)}
                      </span>
                    </td>
                    <td className="py-3 pr-4 font-mono text-xs text-slate-500">#{appt.slotId}</td>
                    <td className="py-3">
                      <span className="rounded-full bg-emerald-100 px-2.5 py-0.5 text-xs font-semibold text-emerald-800">
                        {appt.status}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  )
}
