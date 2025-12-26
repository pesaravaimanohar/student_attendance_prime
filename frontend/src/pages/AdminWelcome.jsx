import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { authService } from '../services/authService'
import './Welcome.css'

const AdminWelcome = () => {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const fetchData = async () => {
      try {
        const response = await authService.getAdminHome()
        setData(response)
      } catch (error) {
        console.error('Error fetching admin data:', error)
      } finally {
        setLoading(false)
      }
    }
    fetchData()
  }, [])

  const handleLogout = () => {
    logout()
    window.location.href = '/login'
  }

  if (loading) {
    return <div className="loading">Loading...</div>
  }

  return (
    <div className="welcome-container">
      <div className="welcome-card admin-card">
        <div className="welcome-header">
          <div className="header-content">
            <h1>👨‍💼 Admin Dashboard</h1>
            <p>Welcome back, {user?.username}!</p>
          </div>
          <button onClick={handleLogout} className="logout-button">
            Logout
          </button>
        </div>

        <div className="welcome-content">
          <div className="info-card">
            <h2>System Overview</h2>
            <p className="message">{data?.message}</p>
            <div className="details">
              <div className="detail-item">
                <span className="label">Role:</span>
                <span className="value">{data?.role}</span>
              </div>
              <div className="detail-item">
                <span className="label">Access Level:</span>
                <span className="value">{data?.access}</span>
              </div>
            </div>
          </div>

          <div className="features-grid">
            <div className="feature-card" onClick={() => navigate('/admin/students')}>
              <div className="feature-icon">👥</div>
              <h3>Student Management</h3>
              <p>Add and manage students</p>
            </div>
            <div className="feature-card" onClick={() => navigate('/admin/subjects')}>
              <div className="feature-icon">📚</div>
              <h3>Subject Management</h3>
              <p>Create and manage subjects</p>
            </div>
            <div className="feature-card" onClick={() => navigate('/admin/classes')}>
              <div className="feature-icon">🏫</div>
              <h3>Class Management</h3>
              <p>Create classes and assign to faculty/students</p>
            </div>
            <div className="feature-card">
              <div className="feature-icon">📊</div>
              <h3>System Reports</h3>
              <p>View comprehensive system analytics</p>
            </div>
            <div className="feature-card">
              <div className="feature-icon">⚙️</div>
              <h3>Settings</h3>
              <p>Configure system-wide settings</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

export default AdminWelcome

