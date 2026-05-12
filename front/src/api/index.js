import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: { 'Content-Type': 'application/json' }
})

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

api.interceptors.response.use(
  response => response.data,
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/'
    }
    return Promise.reject(error.response?.data || { message: '网络错误，请稍后重试' })
  }
)

/* ── Auth ─────────────────────────────────────── */
// POST /api/auth/employee/login   body: { username, password }
// POST /api/auth/admin/login      body: { username, password }
// POST /api/auth/logout
// GET  /api/auth/me
export const authApi = {
  employeeLogin: data => api.post('/auth/employee/login', data),
  adminLogin:    data => api.post('/auth/admin/login', data),
  logout:        ()   => api.post('/auth/logout'),
  getMe:         ()   => api.get('/auth/me')
}

/* ── Employee – Attendance ────────────────────── */
// GET  /api/employee/attendance/today
//   res: { checkedIn: bool, checkInTime: "HH:mm:ss"|null, checkOutTime: "HH:mm:ss"|null, workHours: number|null }
// POST /api/employee/attendance/checkin
// POST /api/employee/attendance/checkout
// GET  /api/employee/attendance/monthly?year=&month=
//   res: [ { date, weekday, checkInTime, checkOutTime, workHours, status } ]
export const attendanceApi = {
  getToday:        ()           => api.get('/employee/attendance/today'),
  checkIn:         ()           => api.post('/employee/attendance/checkin'),
  checkOut:        ()           => api.post('/employee/attendance/checkout'),
  getMonthly:      (year, month) => api.get('/employee/attendance/monthly', { params: { year, month } })
}

/* ── Employee – Leave ─────────────────────────── */
// GET  /api/employee/leave
//   res: [ { id, type, startDate, endDate, days, reason, status, approverComment, createdAt } ]
// POST /api/employee/leave
//   body: { type, startDate, endDate, days, reason }
export const leaveApi = {
  getList:  () => api.get('/employee/leave'),
  apply:    data => api.post('/employee/leave', data)
}

/* ── Employee – Messages ──────────────────────── */
// GET  /api/employee/messages
//   res: [ { id, fromName, content, createdAt, read } ]
// PUT  /api/employee/messages/:id/read
export const messageApi = {
  getList:   ()  => api.get('/employee/messages'),
  markRead:  id  => api.put(`/employee/messages/${id}/read`)
}

/* ── Admin – Employees ────────────────────────── */
// GET  /api/admin/employees
//   res: [ { id, name, department, position, email } ]
export const adminEmployeeApi = {
  getList: () => api.get('/admin/employees')
}

/* ── Admin – Attendance ───────────────────────── */
// GET  /api/admin/attendance?year=&month=&employeeId=
//   res: [ { employeeId, employeeName, department, records: [...] } ]
export const adminAttendanceApi = {
  getAll: params => api.get('/admin/attendance', { params })
}

/* ── Admin – Leave ────────────────────────────── */
// GET  /api/admin/leave?status=pending|all
//   res: [ { id, employeeId, employeeName, department, type, startDate, endDate, days, reason, status, approverComment, createdAt } ]
// PUT  /api/admin/leave/:id/approve
// PUT  /api/admin/leave/:id/reject   body: { reason }
export const adminLeaveApi = {
  getList:  params => api.get('/admin/leave', { params }),
  approve:  id     => api.put(`/admin/leave/${id}/approve`),
  reject:   (id, data) => api.put(`/admin/leave/${id}/reject`, data)
}

/* ── Admin – Messages ─────────────────────────── */
// GET  /api/admin/messages
//   res: [ { id, toId, toName, content, createdAt, isBroadcast } ]
// POST /api/admin/messages/send       body: { toId, content }
// POST /api/admin/messages/broadcast  body: { content }
export const adminMessageApi = {
  getList:    ()     => api.get('/admin/messages'),
  send:       data   => api.post('/admin/messages/send', data),
  broadcast:  data   => api.post('/admin/messages/broadcast', data)
}

/* ── Employee – Profile ───────────────────────── */
// GET  /api/employee/profile
// PUT  /api/employee/profile/basic   body: { birthday, joinDate, nationality, gender, bio }
// POST /api/employee/profile/skills         body: { skillName, level }
// DELETE /api/employee/profile/skills/:id
// POST /api/employee/profile/projects       body: { name, role, startDate, endDate, description }
// DELETE /api/employee/profile/projects/:id
// POST /api/employee/profile/certifications body: { name, issuer, issueDate, expireDate }
// DELETE /api/employee/profile/certifications/:id
export const profileApi = {
  getProfile:          ()     => api.get('/employee/profile'),
  updateBasic:         data   => api.put('/employee/profile/basic', data),
  addSkill:            data   => api.post('/employee/profile/skills', data),
  deleteSkill:         id     => api.delete(`/employee/profile/skills/${id}`),
  addProject:          data   => api.post('/employee/profile/projects', data),
  deleteProject:       id     => api.delete(`/employee/profile/projects/${id}`),
  addCertification:    data   => api.post('/employee/profile/certifications', data),
  deleteCertification: id     => api.delete(`/employee/profile/certifications/${id}`)
}

export default api
