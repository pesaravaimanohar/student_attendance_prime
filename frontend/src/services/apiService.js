import axios from 'axios'

const API_BASE_URL = '/api'

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
})

// Add token to requests
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// Handle 401 errors
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export const apiService = {
  // ========== ADMIN APIs ==========
  
  // Classes
  createClass: async (data) => {
    const response = await api.post('/admin/classes', data)
    return response.data
  },

  getAllClasses: async () => {
    const response = await api.get('/admin/classes')
    return response.data
  },

  // Students
  createStudent: async (data) => {
    const response = await api.post('/admin/students', data)
    return response.data
  },

  getAllStudents: async () => {
    const response = await api.get('/admin/students')
    return response.data
  },

  getStudentsByClass: async (classId) => {
    const response = await api.get(`/admin/students/class/${classId}`)
    return response.data
  },

  // Faculty
  createFaculty: async (data) => {
    const response = await api.post('/admin/faculty', data)
    return response.data
  },

  getAllFaculty: async () => {
    const response = await api.get('/admin/faculty')
    return response.data
  },

  deleteFaculty: async (facultyId) => {
    const response = await api.delete(`/admin/faculty/${facultyId}`)
    return response.data
  },

  // Subject Assignment
  assignSubjects: async (data) => {
    const response = await api.post('/admin/assign-subject', data)
    return response.data
  },

  // Class Assignment
  assignClasses: async (data) => {
    const response = await api.post('/admin/assign-class', data)
    return response.data
  },

  // Faculty Face Registration
  registerFacultyFace: async (data) => {
    const response = await api.post('/admin/register-faculty-face', data)
    return response.data
  },

  // ========== FACULTY APIs ==========

  // Student Face Registration
  registerStudentFace: async (data) => {
    const response = await api.post('/faculty/register-student-face', data)
    return response.data
  },

  // Attendance Sessions
  startAttendanceSession: async (data) => {
    const response = await api.post('/faculty/start-attendance', data)
    return response.data
  },

  closeAttendanceSession: async (sessionId) => {
    const response = await api.post(`/faculty/close-attendance/${sessionId}`)
    return response.data
  },

  getFacultySessions: async () => {
    const response = await api.get('/faculty/sessions')
    return response.data
  },

  // Attendance Reports
  getAttendanceReport: async (sessionId) => {
    const response = await api.get(`/faculty/attendance-report/${sessionId}`)
    return response.data
  },

  // Faculty Own Attendance
  markFacultyAttendance: async (data) => {
    const response = await api.post('/faculty/mark-own-attendance', data)
    return response.data
  },

  getFacultyAttendance: async () => {
    const response = await api.get('/faculty/my-attendance')
    return response.data
  },

  // ========== STUDENT APIs ==========

  // Mark Attendance
  markAttendance: async (data) => {
    const response = await api.post('/student/mark-attendance', data)
    return response.data
  },

  // Get Attendance
  getStudentAttendance: async () => {
    const response = await api.get('/student/attendance')
    return response.data
  },

  // ========== SUBJECT APIs (for dropdowns) ==========
  
  createSubject: async (data) => {
    const response = await api.post('/admin/subjects', data)
    return response.data
  },

  getAllSubjects: async () => {
    const response = await api.get('/admin/subjects')
    return response.data
  },
}
