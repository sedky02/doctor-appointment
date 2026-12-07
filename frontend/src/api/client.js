const STORAGE_KEY = 'medbook_auth'

export function getStoredAuth() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    return raw ? JSON.parse(raw) : null
  } catch {
    return null
  }
}

export function setStoredAuth(auth) {
  if (auth) {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(auth))
  } else {
    localStorage.removeItem(STORAGE_KEY)
  }
}

export class ApiError extends Error {
  constructor(status, message) {
    super(message)
    this.status = status
  }
}

async function request(path, { method = 'GET', body, token } = {}) {
  const headers = {}
  if (body !== undefined) {
    headers['Content-Type'] = 'application/json'
  }
  const authToken = token ?? getStoredAuth()?.token
  if (authToken) {
    headers['Authorization'] = `Bearer ${authToken}`
  }

  const res = await fetch(path, {
    method,
    headers,
    body: body !== undefined ? JSON.stringify(body) : undefined,
  })

  const text = await res.text()
  let data = null
  if (text) {
    try {
      data = JSON.parse(text)
    } catch {
      data = { message: text }
    }
  }

  if (!res.ok) {
    const msg =
      data?.error ||
      data?.message ||
      (res.status === 503
        ? 'Service unavailable (check Eureka registration)'
        : `Request failed with status ${res.status}`)
    throw new ApiError(res.status, msg)
  }

  return data
}

export const api = {
  login: (username, password) =>
    request('/auth/login', { method: 'POST', body: { username, password }, token: '' }),

  registerPatient: (username, password) =>
    request('/auth/register', { method: 'POST', body: { username, password }, token: '' }),

  registerDoctorAccount: (username, password) =>
    request('/auth/register-doctor', { method: 'POST', body: { username, password } }),

  getDoctors: () => request('/doctors'),

  createDoctor: (name, specialty, username) =>
    request('/doctors', { method: 'POST', body: { name, specialty, username } }),

  getDoctorSlots: (doctorId, status) => {
    const query = status ? `?status=${encodeURIComponent(status)}` : ''
    return request(`/doctors/${doctorId}/slots${query}`)
  },

  createSlot: (doctorId, startTime, endTime) =>
    request(`/doctors/${doctorId}/slots`, {
      method: 'POST',
      body: { startTime, endTime },
    }),

  bookAppointment: (doctorId, slotId) =>
    request('/appointments', { method: 'POST', body: { doctorId, slotId } }),

  getMyAppointments: () => request('/appointments/me'),

  getMyNotifications: () => request('/notifications/me'),

  getAllNotifications: () => request('/notifications'),
}
