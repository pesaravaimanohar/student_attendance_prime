import { useState, useEffect, useRef } from 'react'
import { useNavigate } from 'react-router-dom'
import { apiService } from '../services/apiService'
import './FaceRegistration.css'

const FaceRegistration = () => {
  const [students, setStudents] = useState([])
  const [selectedStudent, setSelectedStudent] = useState('')
  const [cameraActive, setCameraActive] = useState(false)
  const [scanning, setScanning] = useState(false)
  const [scanProgress, setScanProgress] = useState(0)
  const [capturedImage, setCapturedImage] = useState(null)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [loading, setLoading] = useState(false)
  const [loadingStudents, setLoadingStudents] = useState(true)
  const [registrationComplete, setRegistrationComplete] = useState(false)
  const videoRef = useRef(null)
  const canvasRef = useRef(null)
  const scanIntervalRef = useRef(null)
  const navigate = useNavigate()

  useEffect(() => {
    loadStudents()
    return () => {
      // Cleanup camera on unmount
      stopCamera()
      if (scanIntervalRef.current) {
        clearInterval(scanIntervalRef.current)
      }
    }
  }, [])

  useEffect(() => {
    // Auto-start camera when student is selected
    if (selectedStudent && !cameraActive && !registrationComplete) {
      startCamera()
    }
  }, [selectedStudent])

  const loadStudents = async () => {
    try {
      const data = await apiService.getAllStudents()
      // Filter students who haven't registered face
      const unregistered = data.filter(s => !s.faceRegistered)
      setStudents(unregistered)
    } catch (err) {
      setError('Failed to load students: ' + (err.response?.data?.error || err.message))
    } finally {
      setLoadingStudents(false)
    }
  }

  const startCamera = async () => {
    try {
      const stream = await navigator.mediaDevices.getUserMedia({ 
        video: { 
          facingMode: 'user',
          width: { ideal: 640 },
          height: { ideal: 480 }
        } 
      })
      if (videoRef.current) {
        videoRef.current.srcObject = stream
        setCameraActive(true)
        setError('')
      }
    } catch (err) {
      setError('Failed to access camera: ' + err.message)
      setCameraActive(false)
    }
  }

  const stopCamera = () => {
    if (videoRef.current && videoRef.current.srcObject) {
      videoRef.current.srcObject.getTracks().forEach(track => track.stop())
      setCameraActive(false)
    }
    if (scanIntervalRef.current) {
      clearInterval(scanIntervalRef.current)
      scanIntervalRef.current = null
    }
    setScanning(false)
    setScanProgress(0)
  }

  const startFaceScan = () => {
    if (!cameraActive || !selectedStudent) {
      setError('Please select a student and ensure camera is active')
      return
    }

    setScanning(true)
    setScanProgress(0)
    setError('')
    setSuccess('')

    // Simulate face scanning progress
    let progress = 0
    scanIntervalRef.current = setInterval(() => {
      progress += 10
      setScanProgress(progress)

      if (progress >= 100) {
        clearInterval(scanIntervalRef.current)
        scanIntervalRef.current = null
        captureAndRegister()
      }
    }, 200) // Update every 200ms for smooth progress
  }

  const captureAndRegister = async () => {
    if (videoRef.current && canvasRef.current) {
      const canvas = canvasRef.current
      const video = videoRef.current
      canvas.width = video.videoWidth
      canvas.height = video.videoHeight
      const ctx = canvas.getContext('2d')
      ctx.drawImage(video, 0, 0)
      
      const imageData = canvas.toDataURL('image/jpeg', 0.9)
      setCapturedImage(imageData)
      setScanning(false)

      // Automatically register after capture
      await registerFace(imageData)
    }
  }

  const registerFace = async (imageData) => {
    if (!selectedStudent) {
      setError('Please select a student')
      return
    }

    setLoading(true)
    setError('')
    setSuccess('')

    try {
      // Convert base64 image (remove data URL prefix)
      const base64Image = imageData.split(',')[1]

      await apiService.registerFace({
        studentId: parseInt(selectedStudent),
        faceImage: base64Image,
      })
      
      setSuccess('Face registered successfully! Student can now use face recognition for attendance.')
      setRegistrationComplete(true)
      stopCamera()
      
      // Reload students list after a delay
      setTimeout(() => {
        setSelectedStudent('')
        setCapturedImage(null)
        setRegistrationComplete(false)
        loadStudents()
      }, 3000)
    } catch (err) {
      setError(err.response?.data?.error || err.message || 'Failed to register face')
      setScanning(false)
      setScanProgress(0)
    } finally {
      setLoading(false)
    }
  }

  const handleStudentChange = (studentId) => {
    setSelectedStudent(studentId)
    setCapturedImage(null)
    setRegistrationComplete(false)
    setError('')
    setSuccess('')
    setScanProgress(0)
    if (scanIntervalRef.current) {
      clearInterval(scanIntervalRef.current)
      scanIntervalRef.current = null
    }
    setScanning(false)
  }

  return (
    <div className="face-registration-container">
      <div className="face-registration-card">
        <h1>Register Student Face</h1>
        <p className="subtitle">Select a student and scan their face for attendance verification</p>

        {error && <div className="error-message">{error}</div>}
        {success && <div className="success-message">{success}</div>}

        {loadingStudents ? (
          <div className="loading">Loading students...</div>
        ) : (
          <>
            <div className="form-group">
              <label>Select Student *</label>
              <select
                value={selectedStudent}
                onChange={(e) => handleStudentChange(e.target.value)}
                required
                disabled={scanning || loading}
              >
                <option value="">-- Select a student --</option>
                {students.map(student => (
                  <option key={student.id} value={student.id}>
                    {student.rollNo} - {student.username} ({student.branch})
                  </option>
                ))}
              </select>
              {students.length === 0 && (
                <p className="info-text">All students have registered their faces.</p>
              )}
            </div>

            {selectedStudent && (
              <div className="camera-section">
                <h3>Face Scanning</h3>
                <p className="instruction-text">
                  Position the student's face in the frame. Click "Start Scan" to begin face registration.
                </p>
                
                <div className="camera-wrapper">
                  {cameraActive && (
                    <div className="video-container">
                      <video 
                        ref={videoRef} 
                        autoPlay 
                        playsInline 
                        className="video-preview"
                        style={{ display: scanning || registrationComplete ? 'none' : 'block' }}
                      />
                      {scanning && (
                        <div className="scan-overlay">
                          <div 
                            className="scan-border"
                            style={{
                              borderColor: `rgb(34, 197, 94)`,
                              borderWidth: `${4 + (scanProgress / 10)}px`,
                              opacity: 0.8 + (scanProgress / 500)
                            }}
                          >
                            <div className="scan-progress-text">
                              Scanning... {scanProgress}%
                            </div>
                          </div>
                        </div>
                      )}
                      {capturedImage && !scanning && (
                        <img 
                          src={capturedImage} 
                          alt="Captured" 
                          className="captured-preview"
                        />
                      )}
                      {registrationComplete && (
                        <div className="success-overlay">
                          <div className="success-icon">✓</div>
                          <div className="success-text">Registration Complete!</div>
                        </div>
                      )}
                    </div>
                  )}

                  {!cameraActive && !registrationComplete && (
                    <div className="camera-placeholder">
                      <div className="placeholder-icon">📷</div>
                      <p>Camera not active</p>
                      <button onClick={startCamera} className="camera-button">
                        Start Camera
                      </button>
                    </div>
                  )}
                </div>

                <div className="camera-controls">
                  {cameraActive && !scanning && !registrationComplete && (
                    <>
                      <button 
                        onClick={startFaceScan} 
                        className="scan-button"
                        disabled={loading}
                      >
                        {loading ? 'Processing...' : '📸 Start Scan'}
                      </button>
                      <button 
                        onClick={stopCamera} 
                        className="cancel-button"
                        disabled={loading}
                      >
                        Stop Camera
                      </button>
                    </>
                  )}
                  {scanning && (
                    <div className="scanning-indicator">
                      <div className="spinner"></div>
                      <span>Scanning face... Please keep still</span>
                    </div>
                  )}
                </div>

                <canvas ref={canvasRef} style={{ display: 'none' }} />
              </div>
            )}

            {!selectedStudent && (
              <div className="info-box">
                <p>👆 Select a student from the dropdown above to begin face registration</p>
              </div>
            )}
          </>
        )}

        <button 
          onClick={() => navigate('/faculty/home')} 
          className="back-button"
          disabled={scanning}
        >
          Back to Dashboard
        </button>
      </div>
    </div>
  )
}

export default FaceRegistration
