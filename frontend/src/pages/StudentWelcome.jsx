import { useEffect, useState } from 'react'
import { useAuth } from '../context/AuthContext'
import { authService } from '../services/authService'
import './Welcome.css'

const StudentWelcome = () => {
  const { user, logout } = useAuth()
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const fetchData = async () => {
      try {
        const response = await authService.getStudentHome()
        setData(response)
      } catch (error) {
        console.error('Error fetching student data:', error)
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
      <div className="welcome-card student-card">
        <div className="welcome-header">
          <div className="header-content">
            <h1>🎓 Student Portal</h1>
            <p>Welcome back, {user?.username}!</p>
          </div>
          <button onClick={handleLogout} className="logout-button">
            Logout
          </button>
        </div>

        <div className="welcome-content">
          <div className="info-card">
            <h2>Student Dashboard</h2>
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
            <div className="feature-card">
              <div className="feature-icon">📖</div>
              <h3>My Courses</h3>
              <p>View your enrolled courses</p>
            </div>
            <div className="feature-card">
              <div className="feature-icon">📅</div>
              <h3>Attendance</h3>
              <p>Check your attendance records</p>
            </div>
            <div className="feature-card">
              <div className="feature-icon">📈</div>
              <h3>Grades</h3>
              <p>View your academic performance</p>
            </div>
            <div className="feature-card">
              <div className="feature-icon">📢</div>
              <h3>Announcements</h3>
              <p>Stay updated with latest news</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

export default StudentWelcome

