import { useState, useRef, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { apiService } from '../services/apiService'
import './MarkAttendance.css'

const MarkAttendance = () => {
  const [sessions, setSessions] = useState([])
  const [selectedSession, setSelectedSession] = useState(null)
  const [cameraActive, setCameraActive] = useState(false)
  const [capturedImage, setCapturedImage] = useState(null)
  const [location, setLocation] = useState(null)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const [loadingSessions, setLoadingSessions] = useState(true)
  const videoRef = useRef(null)
  const canvasRef = useRef(null)
  const navigate = useNavigate()

  useEffect(() => {
    loadActiveSessions()
    getCurrentLocation()
  }, [])

  const loadActiveSessions = async () => {
    try {
      // Use my-active endpoint for students to get filtered sessions
      const data = await apiService.getMyActiveSessions()
      setSessions(data)
    } catch (err) {
      setError('Failed to load sessions: ' + (err.response?.data?.error || err.message))
    } finally {
      setLoadingSessions(false)
    }
  }

  const getCurrentLocation = () => {
    if (navigator.geolocation) {
      navigator.geolocation.getCurrentPosition(
        (position) => {
          setLocation({
            latitude: position.coords.latitude,
            longitude: position.coords.longitude,
          })
        },
        (err) => {
          setError('Failed to get location: ' + err.message)
        }
      )
    }
  }

  const startCamera = async () => {
    try {
      const stream = await navigator.mediaDevices.getUserMedia({ 
        video: { facingMode: 'user' } 
      })
      if (videoRef.current) {
        videoRef.current.srcObject = stream
        setCameraActive(true)
      }
    } catch (err) {
      setError('Failed to access camera: ' + err.message)
    }
  }

  const stopCamera = () => {
    if (videoRef.current && videoRef.current.srcObject) {
      videoRef.current.srcObject.getTracks().forEach(track => track.stop())
      setCameraActive(false)
    }
  }

  const capturePhoto = () => {
    if (videoRef.current && canvasRef.current) {
      const canvas = canvasRef.current
      const video = videoRef.current
      canvas.width = video.videoWidth
      canvas.height = video.videoHeight
      const ctx = canvas.getContext('2d')
      ctx.drawImage(video, 0, 0)
      
      const imageData = canvas.toDataURL('image/jpeg')
      setCapturedImage(imageData)
      stopCamera()
    }
  }

  const handleMarkAttendance = async () => {
    if (!selectedSession) {
      setError('Please select a session')
      return
    }

    if (!capturedImage) {
      setError('Please capture your face')
      return
    }

    if (!location) {
      setError('Location not available')
      return
    }

    setError('')
    setLoading(true)

    try {
      // Convert base64 image (remove data URL prefix)
      const base64Image = capturedImage.split(',')[1]

      const attendanceData = {
        sessionId: selectedSession.sessionId,
        faceImage: base64Image,
        latitude: location.latitude,
        longitude: location.longitude,
      }

      const response = await apiService.markAttendance(attendanceData)
      alert('Attendance marked successfully!')
      navigate('/student/home')
    } catch (err) {
      setError(err.response?.data?.error || err.message || 'Failed to mark attendance')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="mark-attendance-container">
      <div className="mark-attendance-card">
        <h1>Mark Attendance</h1>

        {error && <div className="error-message">{error}</div>}

        {loadingSessions ? (
          <div className="loading">Loading sessions...</div>
        ) : (
          <>
            <div className="form-group">
              <label>Select Session *</label>
              <select
                value={selectedSession?.sessionId || ''}
                onChange={(e) => {
                  const session = sessions.find(s => s.sessionId === e.target.value)
                  setSelectedSession(session)
                }}
                required
              >
                <option value="">-- Select a session --</option>
                {sessions.map(session => (
                  <option key={session.sessionId} value={session.sessionId}>
                    {session.className} ({new Date(session.startTime).toLocaleString()})
                  </option>
                ))}
              </select>
            </div>

            {selectedSession && (
              <div className="session-info">
                <p><strong>Class:</strong> {selectedSession.className}</p>
                <p><strong>Subject:</strong> {selectedSession.subjectCode} - {selectedSession.subjectName}</p>
                <p><strong>Time:</strong> {new Date(selectedSession.startTime).toLocaleString()} - {new Date(selectedSession.endTime).toLocaleString()}</p>
                {location && (
                  <p><strong>Your Location:</strong> {location.latitude.toFixed(6)}, {location.longitude.toFixed(6)}</p>
                )}
              </div>
            )}

            <div className="camera-section">
              <h3>Face Verification</h3>
              
              {!cameraActive && !capturedImage && (
                <button onClick={startCamera} className="camera-button">
                  📷 Start Camera
                </button>
              )}

              {cameraActive && (
                <div className="camera-preview">
                  <video ref={videoRef} autoPlay playsInline className="video-preview" />
                  <div className="camera-controls">
                    <button onClick={capturePhoto} className="capture-button">
                      📸 Capture
                    </button>
                    <button onClick={stopCamera} className="cancel-button">
                      Cancel
                    </button>
                  </div>
                </div>
              )}

              {capturedImage && (
                <div className="captured-image">
                  <img src={capturedImage} alt="Captured" />
                  <button onClick={() => {
                    setCapturedImage(null)
                    startCamera()
                  }} className="retake-button">
                    Retake
                  </button>
                </div>
              )}

              <canvas ref={canvasRef} style={{ display: 'none' }} />
            </div>

            <button
              onClick={handleMarkAttendance}
              disabled={loading || !selectedSession || !capturedImage || !location}
              className="submit-button"
            >
              {loading ? 'Marking Attendance...' : 'Mark Attendance'}
            </button>
          </>
        )}

        <button onClick={() => navigate('/student/home')} className="back-button">
          Back to Dashboard
        </button>
      </div>
    </div>
  )
}

export default MarkAttendance

