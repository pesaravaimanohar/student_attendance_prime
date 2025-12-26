import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { apiService } from '../services/apiService'
import './ClassManagement.css'

const ClassManagement = () => {
  const [classes, setClasses] = useState([])
  const [faculties, setFaculties] = useState([])
  const [students, setStudents] = useState([])
  const [showClassForm, setShowClassForm] = useState(false)
  const [showFacultyAssignment, setShowFacultyAssignment] = useState(false)
  const [showStudentAssignment, setShowStudentAssignment] = useState(false)
  const [classFormData, setClassFormData] = useState({
    className: '',
    academicYear: '',
    branch: '',
  })
  const [facultyAssignment, setFacultyAssignment] = useState({
    facultyId: '',
    classIds: [],
  })
  const [studentAssignment, setStudentAssignment] = useState({
    classId: '',
    studentIds: [],
  })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const [loadingData, setLoadingData] = useState(true)
  const navigate = useNavigate()

  useEffect(() => {
    loadData()
  }, [])

  const loadData = async () => {
    try {
      const [classesData, facultiesData, studentsData] = await Promise.all([
        apiService.getAllClasses(),
        apiService.getAllFaculty(),
        apiService.getAllStudents(),
      ])
      setClasses(classesData)
      setFaculties(facultiesData)
      setStudents(studentsData)
    } catch (err) {
      setError('Failed to load data: ' + (err.response?.data?.error || err.message))
    } finally {
      setLoadingData(false)
    }
  }

  const handleCreateClass = async (e) => {
    e.preventDefault()
    setError('')
    setLoading(true)

    try {
      await apiService.createClass(classFormData)
      alert('Class created successfully!')
      setShowClassForm(false)
      setClassFormData({ className: '', academicYear: '', branch: '' })
      loadData()
    } catch (err) {
      setError('Failed to create class: ' + (err.response?.data?.error || err.message))
    } finally {
      setLoading(false)
    }
  }

  const handleAssignFaculty = async (e) => {
    e.preventDefault()
    setError('')
    setLoading(true)

    try {
      await apiService.assignClasses({
        facultyId: parseInt(facultyAssignment.facultyId),
        classIds: facultyAssignment.classIds.map(id => parseInt(id)),
      })
      alert('Classes assigned to faculty successfully!')
      setShowFacultyAssignment(false)
      setFacultyAssignment({ facultyId: '', classIds: [] })
      loadData()
    } catch (err) {
      setError('Failed to assign classes: ' + (err.response?.data?.error || err.message))
    } finally {
      setLoading(false)
    }
  }

  const handleAssignStudents = async (e) => {
    e.preventDefault()
    setError('')
    setLoading(true)

    try {
      // Note: This endpoint needs to be created in backend
      // For now, we'll show an alert
      alert('Student assignment feature coming soon!')
      setShowStudentAssignment(false)
      setStudentAssignment({ classId: '', studentIds: [] })
    } catch (err) {
      setError('Failed to assign students: ' + (err.response?.data?.error || err.message))
    } finally {
      setLoading(false)
    }
  }

  if (loadingData) {
    return <div className="loading">Loading...</div>
  }

  return (
    <div className="class-management-container">
      <div className="page-header">
        <h1>Class Management</h1>
        <button onClick={() => navigate('/admin/home')} className="back-button">
          ← Back to Dashboard
        </button>
      </div>

      {error && <div className="error-message">{error}</div>}

      <div className="actions-bar">
        <button onClick={() => setShowClassForm(true)} className="btn-primary">
          + Create New Class
        </button>
        <button onClick={() => setShowFacultyAssignment(true)} className="btn-secondary">
          Assign Classes to Faculty
        </button>
        <button onClick={() => setShowStudentAssignment(true)} className="btn-secondary">
          Assign Students to Class
        </button>
      </div>

      {/* Create Class Form */}
      {showClassForm && (
        <div className="modal-overlay" onClick={() => setShowClassForm(false)}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()}>
            <h2>Create New Class</h2>
            <form onSubmit={handleCreateClass}>
              <div className="form-group">
                <label>Class Name</label>
                <input
                  type="text"
                  value={classFormData.className}
                  onChange={(e) => setClassFormData({ ...classFormData, className: e.target.value })}
                  placeholder="e.g., MCA-1"
                  required
                />
              </div>
              <div className="form-group">
                <label>Academic Year</label>
                <input
                  type="text"
                  value={classFormData.academicYear}
                  onChange={(e) => setClassFormData({ ...classFormData, academicYear: e.target.value })}
                  placeholder="e.g., 2024-2025"
                  required
                />
              </div>
              <div className="form-group">
                <label>Branch</label>
                <input
                  type="text"
                  value={classFormData.branch}
                  onChange={(e) => setClassFormData({ ...classFormData, branch: e.target.value })}
                  placeholder="e.g., MCA, CSE"
                  required
                />
              </div>
              <div className="form-actions">
                <button type="submit" disabled={loading} className="btn-primary">
                  {loading ? 'Creating...' : 'Create Class'}
                </button>
                <button type="button" onClick={() => setShowClassForm(false)} className="btn-secondary">
                  Cancel
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Assign Faculty Form */}
      {showFacultyAssignment && (
        <div className="modal-overlay" onClick={() => setShowFacultyAssignment(false)}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()}>
            <h2>Assign Classes to Faculty</h2>
            <form onSubmit={handleAssignFaculty}>
              <div className="form-group">
                <label>Select Faculty</label>
                <select
                  value={facultyAssignment.facultyId}
                  onChange={(e) => setFacultyAssignment({ ...facultyAssignment, facultyId: e.target.value })}
                  required
                >
                  <option value="">Choose Faculty</option>
                  {faculties.map(f => (
                    <option key={f.id} value={f.id}>
                      {f.name} ({f.employeeId})
                    </option>
                  ))}
                </select>
              </div>
              <div className="form-group">
                <label>Select Classes (Multiple)</label>
                <select
                  multiple
                  value={facultyAssignment.classIds}
                  onChange={(e) => setFacultyAssignment({
                    ...facultyAssignment,
                    classIds: Array.from(e.target.selectedOptions, option => option.value)
                  })}
                  required
                  style={{ minHeight: '150px' }}
                >
                  {classes.map(c => (
                    <option key={c.classId} value={c.classId}>
                      {c.className} - {c.branch} ({c.academicYear})
                    </option>
                  ))}
                </select>
                <small>Hold Ctrl/Cmd to select multiple</small>
              </div>
              <div className="form-actions">
                <button type="submit" disabled={loading} className="btn-primary">
                  {loading ? 'Assigning...' : 'Assign Classes'}
                </button>
                <button type="button" onClick={() => setShowFacultyAssignment(false)} className="btn-secondary">
                  Cancel
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Classes List */}
      <div className="classes-list">
        <h2>All Classes</h2>
        <table>
          <thead>
            <tr>
              <th>Class Name</th>
              <th>Branch</th>
              <th>Academic Year</th>
            </tr>
          </thead>
          <tbody>
            {classes.map(c => (
              <tr key={c.classId}>
                <td>{c.className}</td>
                <td>{c.branch}</td>
                <td>{c.academicYear}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}

export default ClassManagement
