import { Routes, Route, Navigate } from 'react-router-dom'
import Login from './pages/Login'
import AdminWelcome from './pages/AdminWelcome'
import FacultyWelcome from './pages/FacultyWelcome'
import StudentWelcome from './pages/StudentWelcome'
import CreateSession from './pages/CreateSession'
import MarkAttendance from './pages/MarkAttendance'
import StudentManagement from './pages/StudentManagement'
import SubjectAssignment from './pages/SubjectAssignment'
import ClassManagement from './pages/ClassManagement'
import FaceRegistration from './pages/FaceRegistration'
import ProtectedRoute from './components/ProtectedRoute'
import { useAuth } from './context/AuthContext'

function App() {
  const { user } = useAuth()

  return (
    <Routes>
      <Route 
        path="/login" 
        element={user ? <Navigate to={`/${user.role.toLowerCase()}/home`} /> : <Login />} 
      />
      <Route
        path="/admin/home"
        element={
          <ProtectedRoute role="ADMIN">
            <AdminWelcome />
          </ProtectedRoute>
        }
      />
      <Route
        path="/faculty/home"
        element={
          <ProtectedRoute role="FACULTY">
            <FacultyWelcome />
          </ProtectedRoute>
        }
      />
      <Route
        path="/faculty/create-session"
        element={
          <ProtectedRoute role="FACULTY">
            <CreateSession />
          </ProtectedRoute>
        }
      />
      <Route
        path="/faculty/students"
        element={
          <ProtectedRoute role="FACULTY">
            <StudentManagement />
          </ProtectedRoute>
        }
      />
      <Route
        path="/faculty/face-register"
        element={
          <ProtectedRoute role="FACULTY">
            <FaceRegistration />
          </ProtectedRoute>
        }
      />
      <Route
        path="/student/home"
        element={
          <ProtectedRoute role="STUDENT">
            <StudentWelcome />
          </ProtectedRoute>
        }
      />
      <Route
        path="/student/mark-attendance"
        element={
          <ProtectedRoute role="STUDENT">
            <MarkAttendance />
          </ProtectedRoute>
        }
      />
      <Route
        path="/admin/students"
        element={
          <ProtectedRoute role="ADMIN">
            <StudentManagement />
          </ProtectedRoute>
        }
      />
      <Route
        path="/admin/subjects"
        element={
          <ProtectedRoute role="ADMIN">
            <SubjectAssignment />
          </ProtectedRoute>
        }
      />
      <Route
        path="/admin/classes"
        element={
          <ProtectedRoute role="ADMIN">
            <ClassManagement />
          </ProtectedRoute>
        }
      />
      <Route path="/" element={<Navigate to="/login" />} />
      <Route path="*" element={<Navigate to="/login" />} />
    </Routes>
  )
}

export default App

