package com.college.portal.service;

import com.college.portal.dto.*;
import com.college.portal.entity.*;
import com.college.portal.repository.*;
import com.college.portal.service.exception.FaceRecognitionException;
import com.college.portal.util.QRCodeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Faculty service for face registration, attendance sessions, and reports
 */
@Service
public class FacultyService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ClassRepository classRepository;

    @Autowired
    private StudentFaceDataRepository studentFaceDataRepository;

    @Autowired
    private FacultyRepository facultyRepository;

    @Autowired
    private AttendanceSessionRepository attendanceSessionRepository;

    @Autowired
    private AttendanceRecordRepository attendanceRecordRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private FacultyAttendanceRecordRepository facultyAttendanceRecordRepository;

    @Autowired
    private FacultyFaceDataRepository facultyFaceDataRepository;

    @Autowired
    private FaceRecognitionService faceRecognitionService;

    @Autowired
    private QRCodeUtil qrCodeUtil;

    @Value("${face.verification.threshold:0.75}")
    private double verificationThreshold;

    // ========== STUDENT FACE REGISTRATION ==========

    @Transactional
    public StudentFaceData registerStudentFace(Long facultyId, Long classId, String rollNumber, String faceImageBase64) 
            throws FaceRecognitionException {
        // Validate faculty
        Faculty faculty = facultyRepository.findById(facultyId)
                .orElseThrow(() -> new IllegalArgumentException("Faculty not found"));

        // Validate class
        com.college.portal.entity.Class classEntity = classRepository.findById(classId)
                .orElseThrow(() -> new IllegalArgumentException("Class not found"));

        // Find student
        Student student = studentRepository.findByRollNumberAndClassEntity_ClassId(rollNumber, classId)
                .orElseThrow(() -> new IllegalArgumentException(
                    String.format("Student with roll number %s not found in class %s", rollNumber, classEntity.getClassName())));

        // Check if already registered
        if (studentFaceDataRepository.existsByStudentId(student.getId())) {
            throw new IllegalArgumentException("Face already registered for this student");
        }

        // Decode and extract embedding
        byte[] imageBytes = java.util.Base64.getDecoder().decode(faceImageBase64);
        String faceEmbedding = faceRecognitionService.extractFaceEmbedding(imageBytes);

        // Save face data
        StudentFaceData faceData = new StudentFaceData();
        faceData.setStudent(student);
        faceData.setFaceEmbedding(faceEmbedding);
        faceData.setRegisteredBy(faculty);
        faceData.setRegisteredAt(LocalDateTime.now());

        return studentFaceDataRepository.save(faceData);
    }

    // ========== ATTENDANCE SESSION ==========

    @Transactional
    public AttendanceSessionResponse startAttendanceSession(Long facultyId, StartAttendanceSessionRequest request) {
        Faculty faculty = facultyRepository.findById(facultyId)
                .orElseThrow(() -> new IllegalArgumentException("Faculty not found"));

        com.college.portal.entity.Class classEntity = classRepository.findById(request.getClassId())
                .orElseThrow(() -> new IllegalArgumentException("Class not found"));

        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new IllegalArgumentException("Subject not found"));

        // Generate session ID
        String sessionId = "SESSION-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // Generate QR token with expiration
        int expirySeconds = request.getExpirySeconds() != null ? request.getExpirySeconds() : 60;
        String qrToken = qrCodeUtil.generateQRToken(sessionId, request.getClassId(), request.getSubjectId(), expirySeconds);

        // Create session
        AttendanceSession session = new AttendanceSession();
        session.setSessionId(sessionId);
        session.setFaculty(faculty);
        session.setClassEntity(classEntity);
        session.setSubject(subject);
        session.setQrToken(qrToken);
        session.setExpiresAt(LocalDateTime.now().plusSeconds(expirySeconds));
        session.setIsActive(true);
        session.setCreatedAt(LocalDateTime.now());
        session.setExpectedLatitude(request.getLatitude());
        session.setExpectedLongitude(request.getLongitude());
        session.setAllowedRadiusMeters(request.getAllowedRadiusMeters() != null ? 
            request.getAllowedRadiusMeters() : 50.0);

        session = attendanceSessionRepository.save(session);

        // Build response
        AttendanceSessionResponse response = new AttendanceSessionResponse();
        response.setId(session.getId());
        response.setSessionId(session.getSessionId());
        response.setClassId(classEntity.getClassId());
        response.setClassName(classEntity.getClassName());
        response.setSubjectId(subject.getId());
        response.setSubjectCode(subject.getCode());
        response.setSubjectName(subject.getName());
        response.setQrToken(qrToken);
        response.setQrCodeData(qrToken); // QR code data (can be converted to image on frontend)
        response.setExpiresAt(session.getExpiresAt());
        response.setIsActive(session.getIsActive());
        response.setCreatedAt(session.getCreatedAt());

        return response;
    }

    @Transactional
    public void closeAttendanceSession(Long facultyId, String sessionId) {
        AttendanceSession session = attendanceSessionRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        if (!session.getFaculty().getId().equals(facultyId)) {
            throw new IllegalArgumentException("You are not authorized to close this session");
        }

        session.setIsActive(false);
        attendanceSessionRepository.save(session);
    }

    public List<AttendanceSessionResponse> getFacultySessions(Long facultyId) {
        return attendanceSessionRepository.findByFacultyIdAndIsActiveTrue(facultyId).stream()
                .map(this::toSessionResponse)
                .collect(Collectors.toList());
    }

    // ========== ATTENDANCE REPORTS ==========

    public Map<String, Object> getAttendanceReport(Long facultyId, Long sessionId) {
        AttendanceSession session = attendanceSessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        if (!session.getFaculty().getId().equals(facultyId)) {
            throw new IllegalArgumentException("You are not authorized to view this session");
        }

        List<AttendanceRecord> records = attendanceRecordRepository.findBySession(session);
        List<Student> allStudents = studentRepository.findByClassEntity_ClassId(session.getClassEntity().getClassId());

        Map<String, Object> report = new HashMap<>();
        report.put("sessionId", session.getSessionId());
        report.put("className", session.getClassEntity().getClassName());
        report.put("subjectName", session.getSubject().getName());
        report.put("totalStudents", allStudents.size());
        report.put("presentCount", records.size());
        report.put("absentCount", allStudents.size() - records.size());
        report.put("attendanceRecords", records.stream().map(this::toAttendanceRecordDTO).collect(Collectors.toList()));
        report.put("absentStudents", getAbsentStudents(allStudents, records));

        return report;
    }

    // ========== FACULTY OWN ATTENDANCE ==========

    @Transactional
    public FacultyAttendanceRecord markFacultyAttendance(Long facultyId, FacultyAttendanceRequest request) 
            throws FaceRecognitionException {
        Faculty faculty = facultyRepository.findById(facultyId)
                .orElseThrow(() -> new IllegalArgumentException("Faculty not found"));

        // Verify face
        FacultyFaceData faceData = facultyFaceDataRepository.findByFaculty(faculty)
                .orElseThrow(() -> new IllegalArgumentException("Face not registered for faculty"));

        byte[] imageBytes = java.util.Base64.getDecoder().decode(request.getFaceImage());
        String capturedEmbedding = faceRecognitionService.extractFaceEmbedding(imageBytes);
        double similarity = faceRecognitionService.calculateSimilarity(capturedEmbedding, faceData.getFaceEmbedding());

        if (!faceRecognitionService.verifyFace(capturedEmbedding, faceData.getFaceEmbedding(), verificationThreshold)) {
            throw new IllegalArgumentException(
                String.format("Face verification failed. Similarity: %.2f (threshold: %.2f)", similarity, verificationThreshold));
        }

        // Check if already marked today
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime todayEnd = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);

        if (facultyAttendanceRecordRepository.existsByFacultyAndDateBetween(faculty, todayStart, todayEnd)) {
            throw new IllegalArgumentException("Attendance already marked for today");
        }

        // Create attendance record
        FacultyAttendanceRecord record = new FacultyAttendanceRecord();
        record.setFaculty(faculty);
        record.setLatitude(request.getLatitude());
        record.setLongitude(request.getLongitude());
        record.setFaceSimilarityScore(similarity);
        record.setDate(LocalDateTime.now());
        record.setMarkedAt(LocalDateTime.now());

        return facultyAttendanceRecordRepository.save(record);
    }

    public List<FacultyAttendanceRecord> getFacultyAttendanceHistory(Long facultyId) {
        Faculty faculty = facultyRepository.findById(facultyId)
                .orElseThrow(() -> new IllegalArgumentException("Faculty not found"));
        return facultyAttendanceRecordRepository.findByFaculty(faculty);
    }

    // ========== HELPER METHODS ==========

    private AttendanceSessionResponse toSessionResponse(AttendanceSession session) {
        AttendanceSessionResponse response = new AttendanceSessionResponse();
        response.setId(session.getId());
        response.setSessionId(session.getSessionId());
        response.setClassId(session.getClassEntity().getClassId());
        response.setClassName(session.getClassEntity().getClassName());
        response.setSubjectId(session.getSubject().getId());
        response.setSubjectCode(session.getSubject().getCode());
        response.setSubjectName(session.getSubject().getName());
        response.setQrToken(session.getQrToken());
        response.setQrCodeData(session.getQrToken());
        response.setExpiresAt(session.getExpiresAt());
        response.setIsActive(session.getIsActive());
        response.setCreatedAt(session.getCreatedAt());
        return response;
    }

    private Map<String, Object> toAttendanceRecordDTO(AttendanceRecord record) {
        Map<String, Object> dto = new HashMap<>();
        dto.put("studentId", record.getStudent().getId());
        dto.put("rollNumber", record.getStudent().getRollNumber());
        dto.put("name", record.getStudent().getName());
        dto.put("markedAt", record.getMarkedAt());
        dto.put("faceSimilarityScore", record.getFaceSimilarityScore());
        return dto;
    }

    private List<Map<String, Object>> getAbsentStudents(List<Student> allStudents, List<AttendanceRecord> records) {
        Set<Long> presentStudentIds = records.stream()
                .map(r -> r.getStudent().getId())
                .collect(Collectors.toSet());

        return allStudents.stream()
                .filter(s -> !presentStudentIds.contains(s.getId()))
                .map(s -> {
                    Map<String, Object> absent = new HashMap<>();
                    absent.put("studentId", s.getId());
                    absent.put("rollNumber", s.getRollNumber());
                    absent.put("name", s.getName());
                    return absent;
                })
                .collect(Collectors.toList());
    }
}
