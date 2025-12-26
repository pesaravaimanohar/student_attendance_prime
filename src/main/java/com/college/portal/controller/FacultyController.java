package com.college.portal.controller;

import com.college.portal.dto.*;
import com.college.portal.entity.FacultyAttendanceRecord;
import com.college.portal.entity.StudentFaceData;
import com.college.portal.repository.UserRepository;
import com.college.portal.security.JwtUtil;
import com.college.portal.service.FacultyService;
import com.college.portal.service.exception.FaceRecognitionException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Faculty Controller - All faculty operations
 */
@RestController
@RequestMapping("/api/faculty")
@CrossOrigin(origins = "*")
public class FacultyController {

    @Autowired
    private FacultyService facultyService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private com.college.portal.repository.FacultyRepository facultyRepository;

    // ========== STUDENT FACE REGISTRATION ==========

    @PostMapping("/register-student-face")
    @PreAuthorize("hasRole('FACULTY')")
    public ResponseEntity<?> registerStudentFace(
            @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        try {
            Long facultyId = getFacultyIdFromToken(httpRequest);
            Long classId = Long.parseLong(request.get("classId").toString());
            String rollNumber = request.get("rollNumber").toString();
            String faceImage = request.get("faceImage").toString();

            StudentFaceData faceData = facultyService.registerStudentFace(facultyId, classId, rollNumber, faceImage);
            
            Map<String, Object> response = new java.util.HashMap<>();
            response.put("message", "Student face registered successfully");
            response.put("studentId", faceData.getStudent().getId());
            response.put("rollNumber", faceData.getStudent().getRollNumber());
            response.put("registeredAt", faceData.getRegisteredAt());
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (FaceRecognitionException e) {
            return ResponseEntity.status(500).body(Map.of("error", "Face recognition failed: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Registration failed: " + e.getMessage()));
        }
    }

    // ========== ATTENDANCE SESSION ==========

    @PostMapping("/start-attendance")
    @PreAuthorize("hasRole('FACULTY')")
    public ResponseEntity<?> startAttendanceSession(
            @Valid @RequestBody StartAttendanceSessionRequest request,
            HttpServletRequest httpRequest) {
        try {
            Long facultyId = getFacultyIdFromToken(httpRequest);
            AttendanceSessionResponse response = facultyService.startAttendanceSession(facultyId, request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Failed to start session: " + e.getMessage()));
        }
    }

    @PostMapping("/close-attendance/{sessionId}")
    @PreAuthorize("hasRole('FACULTY')")
    public ResponseEntity<?> closeAttendanceSession(
            @PathVariable String sessionId,
            HttpServletRequest httpRequest) {
        try {
            Long facultyId = getFacultyIdFromToken(httpRequest);
            facultyService.closeAttendanceSession(facultyId, sessionId);
            return ResponseEntity.ok(Map.of("message", "Session closed successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Failed to close session: " + e.getMessage()));
        }
    }

    @GetMapping("/sessions")
    @PreAuthorize("hasRole('FACULTY')")
    public ResponseEntity<List<AttendanceSessionResponse>> getMySessions(HttpServletRequest httpRequest) {
        Long facultyId = getFacultyIdFromToken(httpRequest);
        List<AttendanceSessionResponse> sessions = facultyService.getFacultySessions(facultyId);
        return ResponseEntity.ok(sessions);
    }

    // ========== ATTENDANCE REPORTS ==========

    @GetMapping("/attendance-report/{sessionId}")
    @PreAuthorize("hasRole('FACULTY')")
    public ResponseEntity<?> getAttendanceReport(
            @PathVariable Long sessionId,
            HttpServletRequest httpRequest) {
        try {
            Long facultyId = getFacultyIdFromToken(httpRequest);
            Map<String, Object> report = facultyService.getAttendanceReport(facultyId, sessionId);
            return ResponseEntity.ok(report);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Failed to get report: " + e.getMessage()));
        }
    }

    // ========== FACULTY OWN ATTENDANCE ==========

    @PostMapping("/mark-own-attendance")
    @PreAuthorize("hasRole('FACULTY')")
    public ResponseEntity<?> markOwnAttendance(
            @Valid @RequestBody FacultyAttendanceRequest request,
            HttpServletRequest httpRequest) {
        try {
            Long facultyId = getFacultyIdFromToken(httpRequest);
            FacultyAttendanceRecord record = facultyService.markFacultyAttendance(facultyId, request);
            
            Map<String, Object> response = new java.util.HashMap<>();
            response.put("message", "Attendance marked successfully");
            response.put("date", record.getDate());
            response.put("faceSimilarityScore", record.getFaceSimilarityScore());
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (FaceRecognitionException e) {
            return ResponseEntity.status(500).body(Map.of("error", "Face verification failed: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Failed to mark attendance: " + e.getMessage()));
        }
    }

    @GetMapping("/my-attendance")
    @PreAuthorize("hasRole('FACULTY')")
    public ResponseEntity<List<FacultyAttendanceRecord>> getMyAttendance(HttpServletRequest httpRequest) {
        Long facultyId = getFacultyIdFromToken(httpRequest);
        List<FacultyAttendanceRecord> records = facultyService.getFacultyAttendanceHistory(facultyId);
        return ResponseEntity.ok(records);
    }

    @GetMapping("/home")
    @PreAuthorize("hasRole('FACULTY')")
    public ResponseEntity<Map<String, Object>> facultyHome() {
        Map<String, Object> response = new java.util.HashMap<>();
        response.put("message", "Welcome to Faculty Dashboard");
        response.put("role", "FACULTY");
        response.put("access", "Faculty management access");
        return ResponseEntity.ok(response);
    }

    // ========== HELPER METHODS ==========

    private Long getFacultyIdFromToken(HttpServletRequest request) {
        String token = extractToken(request);
        String username = jwtUtil.getUsernameFromToken(token);
        Long userId = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getId();
        return facultyServiceHelper.getFacultyByUserId(userId).getId();
    }

    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        throw new RuntimeException("No valid token found");
    }
}
