import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { apiService } from '../services/apiService'
import './CreateSession.css'

const CreateSession = () => {
  const [classes, setClasses] = useState([])
  const [subjects, setSubjects] = useState([])
  const [formData, setFormData] = useState({
    classId: '',
    subjectId: '',
    expirySeconds: '60',
    latitude: '',
    longitude: '',
    allowedRadiusMeters: '50',
  })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const [locationLoading, setLocationLoading] = useState(false)
  const [loadingData, setLoadingData] = useState(true)
  const [sessionCreated, setSessionCreated] = useState(null)
  const navigate = useNavigate()

  useEffect(() => {
    loadData()
  }, [])

  const loadData = async () => {
    try {
      const [classesData, subjectsData] = await Promise.all([
        apiService.getAllClasses(),
        apiService.getAllSubjects(),
      ])
      setClasses(classesData)
      setSubjects(subjectsData)
    } catch (err) {
      setError('Failed to load data: ' + (err.response?.data?.error || err.message))
    } finally {
      setLoadingData(false)
    }
  }

  const getCurrentLocation = () => {
    setLocationLoading(true)
    if (navigator.geolocation) {
      navigator.geolocation.getCurrentPosition(
        (position) => {
          setFormData(prev => ({
            ...prev,
            latitude: position.coords.latitude.toFixed(6),
            longitude: position.coords.longitude.toFixed(6),
          }))
          setLocationLoading(false)
        },
        (err) => {
          setError('Failed to get location: ' + err.message)
          setLocationLoading(false)
        }
      )
    } else {
      setError('Geolocation is not supported by your browser')
      setLocationLoading(false)
    }
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    setLoading(true)

    try {
      const sessionData = {
        classId: parseInt(formData.classId),
        subjectId: parseInt(formData.subjectId),
        expirySeconds: parseInt(formData.expirySeconds),
        latitude: formData.latitude ? parseFloat(formData.latitude) : null,
        longitude: formData.longitude ? parseFloat(formData.longitude) : null,
        allowedRadiusMeters: formData.allowedRadiusMeters ? parseFloat(formData.allowedRadiusMeters) : 50.0,
      }

      const response = await apiService.startAttendanceSession(sessionData)
      setSessionCreated(response)
      alert('Attendance session created successfully!')
      
      // Reset form
      setFormData({
        classId: '',
        subjectId: '',
        expirySeconds: '60',
        latitude: '',
        longitude: '',
        allowedRadiusMeters: '50',
      })
    } catch (err) {
      setError('Failed to create session: ' + (err.response?.data?.error || err.message))
    } finally {
      setLoading(false)
    }
  }

  if (loadingData) {
    return <div className="loading">Loading...</div>
  }

  return (
    <div className="create-session-container">
      <div className="page-header">
        <h1>Create Attendance Session</h1>
        <button onClick={() => navigate('/faculty/home')} className="back-button">
          ← Back to Dashboard
        </button>
      </div>

      {error && <div className="error-message">{error}</div>}

      {sessionCreated && (
        <div className="session-info">
          <h2>Session Created Successfully!</h2>
          <div className="qr-code-section">
            <p><strong>Session ID:</strong> {sessionCreated.sessionId}</p>
            <p><strong>QR Token:</strong> {sessionCreated.qrToken}</p>
            <p><strong>Expires At:</strong> {new Date(sessionCreated.expiresAt).toLocaleString()}</p>
            <p className="note">Display this QR code in the classroom for students to scan.</p>
          </div>
        </div>
      )}

      <form onSubmit={handleSubmit} className="session-form">
        <div className="form-group">
          <label>Class</label>
          <select
            value={formData.classId}
            onChange={(e) => setFormData({ ...formData, classId: e.target.value })}
            required
          >
            <option value="">Select Class</option>
            {classes.map(c => (
              <option key={c.classId} value={c.classId}>
                {c.className} - {c.branch}
              </option>
            ))}
          </select>
        </div>

        <div className="form-group">
          <label>Subject</label>
          <select
            value={formData.subjectId}
            onChange={(e) => setFormData({ ...formData, subjectId: e.target.value })}
            required
          >
            <option value="">Select Subject</option>
            {subjects.map(s => (
              <option key={s.id} value={s.id}>
                {s.code} - {s.name}
              </option>
            ))}
          </select>
        </div>

        <div className="form-group">
          <label>Expiry Time (seconds)</label>
          <input
            type="number"
            value={formData.expirySeconds}
            onChange={(e) => setFormData({ ...formData, expirySeconds: e.target.value })}
            min="30"
            max="300"
            required
          />
          <small>QR code will expire after this time</small>
        </div>

        <div className="location-section">
          <h3>Location Settings (Optional)</h3>
          <button type="button" onClick={getCurrentLocation} disabled={locationLoading} className="btn-secondary">
            {locationLoading ? 'Getting Location...' : 'Use Current Location'}
          </button>

          <div className="form-group">
            <label>Latitude</label>
            <input
              type="number"
              step="0.000001"
              value={formData.latitude}
              onChange={(e) => setFormData({ ...formData, latitude: e.target.value })}
              placeholder="Optional"
            />
          </div>

          <div className="form-group">
            <label>Longitude</label>
            <input
              type="number"
              step="0.000001"
              value={formData.longitude}
              onChange={(e) => setFormData({ ...formData, longitude: e.target.value })}
              placeholder="Optional"
            />
          </div>

          <div className="form-group">
            <label>Allowed Radius (meters)</label>
            <input
              type="number"
              value={formData.allowedRadiusMeters}
              onChange={(e) => setFormData({ ...formData, allowedRadiusMeters: e.target.value })}
              min="10"
              max="500"
            />
            <small>Students must be within this radius to mark attendance</small>
          </div>
        </div>

        <div className="form-actions">
          <button type="submit" disabled={loading} className="btn-primary">
            {loading ? 'Creating Session...' : 'Create Session'}
          </button>
          <button type="button" onClick={() => navigate('/faculty/home')} className="btn-secondary">
            Cancel
          </button>
        </div>
      </form>
    </div>
  )
}

export default CreateSession
