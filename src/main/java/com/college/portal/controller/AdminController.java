package com.college.portal.controller;

import com.college.portal.dto.*;
import com.college.portal.entity.Class;
import com.college.portal.entity.Faculty;
import com.college.portal.entity.FacultyFaceData;
import com.college.portal.entity.Student;
import com.college.portal.repository.UserRepository;
import com.college.portal.security.JwtUtil;
import com.college.portal.service.AdminService;
import com.college.portal.service.FacultyService;
import com.college.portal.service.exception.FaceRecognitionException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Admin Controller - All admin operations
 */
@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    // ========== CLASS MANAGEMENT ==========

    @PostMapping("/classes")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createClass(@Valid @RequestBody CreateClassRequest request) {
        try {
            Class classEntity = adminService.createClass(request);
            return ResponseEntity.ok(classEntity);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Failed to create class: " + e.getMessage()));
        }
    }

    @GetMapping("/classes")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Class>> getAllClasses() {
        List<Class> classes = adminService.getAllClasses();
        return ResponseEntity.ok(classes);
    }

    // ========== STUDENT MANAGEMENT ==========

    @PostMapping("/students")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createStudent(@Valid @RequestBody CreateStudentRequest request) {
        try {
            Student student = adminService.createStudent(request);
            return ResponseEntity.ok(student);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Failed to create student: " + e.getMessage()));
        }
    }

    @GetMapping("/students")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Student>> getAllStudents() {
        List<Student> students = adminService.getAllStudents();
        return ResponseEntity.ok(students);
    }

    @GetMapping("/students/class/{classId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Student>> getStudentsByClass(@PathVariable Long classId) {
        List<Student> students = adminService.getStudentsByClass(classId);
        return ResponseEntity.ok(students);
    }

    // ========== FACULTY MANAGEMENT ==========

    @PostMapping("/faculty")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createFaculty(@Valid @RequestBody CreateFacultyRequest request) {
        try {
            Faculty faculty = adminService.createFaculty(request);
            return ResponseEntity.ok(faculty);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Failed to create faculty: " + e.getMessage()));
        }
    }

    @DeleteMapping("/faculty/{facultyId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteFaculty(@PathVariable Long facultyId) {
        try {
            adminService.deleteFaculty(facultyId);
            return ResponseEntity.ok(Map.of("message", "Faculty deleted successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Failed to delete faculty: " + e.getMessage()));
        }
    }

    @GetMapping("/faculty")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Faculty>> getAllFaculty() {
        List<Faculty> faculty = adminService.getAllFaculty();
        return ResponseEntity.ok(faculty);
    }

    // ========== SUBJECT ASSIGNMENT ==========

    @PostMapping("/assign-subject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> assignSubjects(@Valid @RequestBody AssignSubjectRequest request) {
        try {
            adminService.assignSubjectsToFaculty(request);
            return ResponseEntity.ok(Map.of("message", "Subjects assigned successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Failed to assign subjects: " + e.getMessage()));
        }
    }

    // ========== CLASS ASSIGNMENT ==========

    @PostMapping("/assign-class")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> assignClasses(@Valid @RequestBody AssignClassRequest request) {
        try {
            adminService.assignClassesToFaculty(request);
            return ResponseEntity.ok(Map.of("message", "Classes assigned successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Failed to assign classes: " + e.getMessage()));
        }
    }

    // ========== FACULTY FACE REGISTRATION ==========

    @PostMapping("/register-faculty-face")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> registerFacultyFace(
            @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        try {
            Long facultyId = Long.parseLong(request.get("facultyId").toString());
            String faceImage = request.get("faceImage").toString();

            FacultyFaceData faceData = adminService.registerFacultyFace(facultyId, faceImage);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Faculty face registered successfully");
            response.put("facultyId", faceData.getFaculty().getId());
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

    // ========== SUBJECT MANAGEMENT ==========

    @PostMapping("/subjects")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createSubject(@Valid @RequestBody CreateSubjectRequest request) {
        try {
            Subject subject = adminService.createSubject(request);
            return ResponseEntity.ok(subject);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Failed to create subject: " + e.getMessage()));
        }
    }

    @GetMapping("/subjects")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Subject>> getAllSubjects() {
        List<Subject> subjects = adminService.getAllSubjects();
        return ResponseEntity.ok(subjects);
    }

    @GetMapping("/home")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> adminHome() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Welcome to Admin Dashboard");
        response.put("role", "ADMIN");
        response.put("access", "Full system access");
        return ResponseEntity.ok(response);
    }
}
