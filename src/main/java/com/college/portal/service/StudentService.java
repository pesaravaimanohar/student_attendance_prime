package com.college.portal.service;

import com.college.portal.dto.MarkAttendanceRequest;
import com.college.portal.entity.*;
import com.college.portal.repository.*;
import com.college.portal.service.exception.FaceRecognitionException;
import com.college.portal.util.LocationUtil;
import com.college.portal.util.QRCodeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Student service for marking attendance and viewing records
 */
@Service
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private AttendanceSessionRepository attendanceSessionRepository;

    @Autowired
    private AttendanceRecordRepository attendanceRecordRepository;

    @Autowired
    private StudentFaceDataRepository studentFaceDataRepository;

    @Autowired
    private FaceRecognitionService faceRecognitionService;

    @Autowired
    private QRCodeUtil qrCodeUtil;

    @Autowired
    private LocationUtil locationUtil;

    @Value("${face.verification.threshold:0.75}")
    private double verificationThreshold;

    /**
     * Mark attendance by scanning QR code
     */
    @Transactional
    public AttendanceRecord markAttendance(Long studentId, MarkAttendanceRequest request) 
            throws FaceRecognitionException {
        // Get student
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));

        // Validate QR token
        if (!qrCodeUtil.validateQRToken(request.getQrToken())) {
            throw new IllegalArgumentException("Invalid or expired QR code");
        }

        // Extract session ID from QR token
        String sessionId = qrCodeUtil.getSessionIdFromToken(request.getQrToken());
        if (sessionId == null) {
            throw new IllegalArgumentException("Invalid QR code format");
        }

        // Find active session
        AttendanceSession session = attendanceSessionRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        // Validate session is active
        if (!session.getIsActive()) {
            throw new IllegalArgumentException("Session is not active");
        }

        // Validate session not expired
        if (LocalDateTime.now().isAfter(session.getExpiresAt())) {
            throw new IllegalArgumentException("QR code has expired");
        }

        // Validate student belongs to session class
        if (!student.getClassEntity().getClassId().equals(session.getClassEntity().getClassId())) {
            throw new IllegalArgumentException("You are not enrolled in this class");
        }

        // Check if already marked
        if (attendanceRecordRepository.existsBySessionAndStudent(session, student)) {
            throw new IllegalArgumentException("Attendance already marked for this session");
        }

        // Verify face
        StudentFaceData faceData = studentFaceDataRepository.findByStudent(student)
                .orElseThrow(() -> new IllegalArgumentException("Face not registered. Please contact faculty."));

        byte[] imageBytes = java.util.Base64.getDecoder().decode(request.getFaceImage());
        String capturedEmbedding = faceRecognitionService.extractFaceEmbedding(imageBytes);
        double similarity = faceRecognitionService.calculateSimilarity(capturedEmbedding, faceData.getFaceEmbedding());

        if (!faceRecognitionService.verifyFace(capturedEmbedding, faceData.getFaceEmbedding(), verificationThreshold)) {
            throw new IllegalArgumentException(
                String.format("Face verification failed. Similarity: %.2f (threshold: %.2f)", similarity, verificationThreshold));
        }

        // Validate location if session has location requirements
        if (session.getExpectedLatitude() != null && session.getExpectedLongitude() != null) {
            if (!locationUtil.isWithinRadius(
                    session.getExpectedLatitude(), session.getExpectedLongitude(),
                    request.getLatitude(), request.getLongitude(),
                    session.getAllowedRadiusMeters())) {
                throw new IllegalArgumentException("Location is outside allowed radius");
            }
        }

        // Create attendance record
        AttendanceRecord record = new AttendanceRecord();
        record.setSession(session);
        record.setStudent(student);
        record.setLatitude(request.getLatitude());
        record.setLongitude(request.getLongitude());
        record.setFaceSimilarityScore(similarity);
        record.setMarkedAt(LocalDateTime.now());

        return attendanceRecordRepository.save(record);
    }

    /**
     * Get student attendance records
     */
    public Map<String, Object> getStudentAttendance(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));

        List<AttendanceRecord> records = attendanceRecordRepository.findByStudent(student);

        // Group by subject
        Map<Long, List<AttendanceRecord>> bySubject = records.stream()
                .collect(Collectors.groupingBy(r -> r.getSession().getSubject().getId()));

        List<Map<String, Object>> subjectWiseAttendance = bySubject.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> subjectData = new HashMap<>();
                    Subject subject = entry.getValue().get(0).getSession().getSubject();
                    subjectData.put("subjectId", subject.getId());
                    subjectData.put("subjectCode", subject.getCode());
                    subjectData.put("subjectName", subject.getName());
                    subjectData.put("totalSessions", entry.getValue().size());
                    subjectData.put("attendancePercentage", 100.0); // Calculate based on total sessions
                    subjectData.put("records", entry.getValue().stream().map(this::toRecordDTO).collect(Collectors.toList()));
                    return subjectData;
                })
                .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("studentId", student.getId());
        response.put("rollNumber", student.getRollNumber());
        response.put("name", student.getName());
        response.put("totalAttendance", records.size());
        response.put("subjectWiseAttendance", subjectWiseAttendance);

        return response;
    }

    private Map<String, Object> toRecordDTO(AttendanceRecord record) {
        Map<String, Object> dto = new HashMap<>();
        dto.put("sessionId", record.getSession().getSessionId());
        dto.put("subjectCode", record.getSession().getSubject().getCode());
        dto.put("subjectName", record.getSession().getSubject().getName());
        dto.put("className", record.getSession().getClassEntity().getClassName());
        dto.put("markedAt", record.getMarkedAt());
        dto.put("faceSimilarityScore", record.getFaceSimilarityScore());
        return dto;
    }
}

