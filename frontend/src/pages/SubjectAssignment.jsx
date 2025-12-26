import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { apiService } from '../services/apiService'
import './SubjectAssignment.css'

const SubjectAssignment = () => {
  const [subjects, setSubjects] = useState([])
  const [faculties, setFaculties] = useState([])
  const [showSubjectForm, setShowSubjectForm] = useState(false)
  const [subjectFormData, setSubjectFormData] = useState({
    code: '',
    name: '',
    description: '',
  })
  const [assignmentData, setAssignmentData] = useState({
    facultyId: '',
    subjectIds: [],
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
      const [subjectsData, facultiesData] = await Promise.all([
        apiService.getAllSubjects(),
        apiService.getAllFaculty(),
      ])
      setSubjects(subjectsData)
      setFaculties(facultiesData)
    } catch (err) {
      setError('Failed to load data: ' + (err.response?.data?.error || err.message))
    } finally {
      setLoadingData(false)
    }
  }

  const handleCreateSubject = async (e) => {
    e.preventDefault()
    setError('')
    setLoading(true)

    try {
      await apiService.createSubject(subjectFormData)
      alert('Subject created successfully!')
      setShowSubjectForm(false)
      setSubjectFormData({ code: '', name: '', description: '' })
      loadData()
    } catch (err) {
      setError('Failed to create subject: ' + (err.response?.data?.error || err.message))
    } finally {
      setLoading(false)
    }
  }

  const handleAssignSubjects = async (e) => {
    e.preventDefault()
    setError('')
    setLoading(true)

    try {
      await apiService.assignSubjects({
        facultyId: parseInt(assignmentData.facultyId),
        subjectIds: assignmentData.subjectIds.map(id => parseInt(id)),
      })
      alert('Subjects assigned to faculty successfully!')
      setAssignmentData({ facultyId: '', subjectIds: [] })
      loadData()
    } catch (err) {
      setError('Failed to assign subjects: ' + (err.response?.data?.error || err.message))
    } finally {
      setLoading(false)
    }
  }

  if (loadingData) {
    return <div className="loading">Loading...</div>
  }

  return (
    <div className="subject-assignment-container">
      <div className="page-header">
        <h1>Subject Management</h1>
        <button onClick={() => navigate('/admin/home')} className="back-button">
          ← Back to Dashboard
        </button>
      </div>

      {error && <div className="error-message">{error}</div>}

      <div className="actions-bar">
        <button onClick={() => setShowSubjectForm(true)} className="btn-primary">
          + Create New Subject
        </button>
      </div>

      {/* Create Subject Form */}
      {showSubjectForm && (
        <div className="modal-overlay" onClick={() => setShowSubjectForm(false)}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()}>
            <h2>Create New Subject</h2>
            <form onSubmit={handleCreateSubject}>
              <div className="form-group">
                <label>Subject Code</label>
                <input
                  type="text"
                  value={subjectFormData.code}
                  onChange={(e) => setSubjectFormData({ ...subjectFormData, code: e.target.value })}
                  placeholder="e.g., CS101"
                  required
                />
              </div>
              <div className="form-group">
                <label>Subject Name</label>
                <input
                  type="text"
                  value={subjectFormData.name}
                  onChange={(e) => setSubjectFormData({ ...subjectFormData, name: e.target.value })}
                  placeholder="e.g., Data Structures"
                  required
                />
              </div>
              <div className="form-group">
                <label>Description</label>
                <textarea
                  value={subjectFormData.description}
                  onChange={(e) => setSubjectFormData({ ...subjectFormData, description: e.target.value })}
                  rows="3"
                />
              </div>
              <div className="form-actions">
                <button type="submit" disabled={loading} className="btn-primary">
                  {loading ? 'Creating...' : 'Create Subject'}
                </button>
                <button type="button" onClick={() => setShowSubjectForm(false)} className="btn-secondary">
                  Cancel
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Assign Subjects Form */}
      <div className="assignment-section">
        <h2>Assign Subjects to Faculty</h2>
        <form onSubmit={handleAssignSubjects} className="assignment-form">
          <div className="form-group">
            <label>Select Faculty</label>
            <select
              value={assignmentData.facultyId}
              onChange={(e) => setAssignmentData({ ...assignmentData, facultyId: e.target.value })}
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
            <label>Select Subjects (Multiple)</label>
            <select
              multiple
              value={assignmentData.subjectIds}
              onChange={(e) => setAssignmentData({
                ...assignmentData,
                subjectIds: Array.from(e.target.selectedOptions, option => option.value)
              })}
              required
              style={{ minHeight: '150px' }}
            >
              {subjects.map(s => (
                <option key={s.id} value={s.id}>
                  {s.code} - {s.name}
                </option>
              ))}
            </select>
            <small>Hold Ctrl/Cmd to select multiple</small>
          </div>
          <div className="form-actions">
            <button type="submit" disabled={loading} className="btn-primary">
              {loading ? 'Assigning...' : 'Assign Subjects'}
            </button>
          </div>
        </form>
      </div>

      {/* Subjects List */}
      <div className="subjects-list">
        <h2>All Subjects</h2>
        <table>
          <thead>
            <tr>
              <th>Code</th>
              <th>Name</th>
              <th>Description</th>
            </tr>
          </thead>
          <tbody>
            {subjects.map(s => (
              <tr key={s.id}>
                <td>{s.code}</td>
                <td>{s.name}</td>
                <td>{s.description || '-'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}

export default SubjectAssignment
