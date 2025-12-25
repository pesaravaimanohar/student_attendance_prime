import { Routes, Route, Navigate } from 'react-router-dom'
import Login from './pages/Login'
import AdminWelcome from './pages/AdminWelcome'
import FacultyWelcome from './pages/FacultyWelcome'
import StudentWelcome from './pages/StudentWelcome'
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
        path="/student/home"
        element={
          <ProtectedRoute role="STUDENT">
            <StudentWelcome />
          </ProtectedRoute>
        }
      />
      <Route path="/" element={<Navigate to="/login" />} />
      <Route path="*" element={<Navigate to="/login" />} />
    </Routes>
  )
}

export default App

