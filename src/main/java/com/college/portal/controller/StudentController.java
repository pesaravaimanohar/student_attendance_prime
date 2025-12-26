package com.college.portal.controller;

import com.college.portal.dto.MarkAttendanceRequest;
import com.college.portal.entity.AttendanceRecord;
import com.college.portal.repository.StudentRepository;
import com.college.portal.repository.UserRepository;
import com.college.portal.security.JwtUtil;
import com.college.portal.service.StudentService;
import com.college.portal.service.exception.FaceRecognitionException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Student Controller - All student operations
 */
@RestController
@RequestMapping("/api/student")
@CrossOrigin(origins = "*")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/mark-attendance")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<?> markAttendance(
            @Valid @RequestBody MarkAttendanceRequest request,
            HttpServletRequest httpRequest) {
        try {
            Long studentId = getStudentIdFromToken(httpRequest);
            AttendanceRecord record = studentService.markAttendance(studentId, request);
            
            Map<String, Object> response = new java.util.HashMap<>();
            response.put("message", "Attendance marked successfully");
            response.put("sessionId", record.getSession().getSessionId());
            response.put("markedAt", record.getMarkedAt());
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

    @GetMapping("/attendance")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<?> getAttendance(HttpServletRequest httpRequest) {
        try {
            Long studentId = getStudentIdFromToken(httpRequest);
            Map<String, Object> attendance = studentService.getStudentAttendance(studentId);
            return ResponseEntity.ok(attendance);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Failed to get attendance: " + e.getMessage()));
        }
    }

    @GetMapping("/home")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Map<String, Object>> studentHome() {
        Map<String, Object> response = new java.util.HashMap<>();
        response.put("message", "Welcome to Student Dashboard");
        response.put("role", "STUDENT");
        response.put("access", "Student portal access");
        return ResponseEntity.ok(response);
    }

    private Long getStudentIdFromToken(HttpServletRequest request) {
        String token = extractToken(request);
        String username = jwtUtil.getUsernameFromToken(token);
        Long userId = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getId();
        return studentRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Student not found"))
                .getId();
    }

    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        throw new RuntimeException("No valid token found");
    }
}
