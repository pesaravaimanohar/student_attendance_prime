package com.college.portal.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Student Controller - secured endpoints for STUDENT role only
 */
@RestController
@RequestMapping("/api/student")
@CrossOrigin(origins = "*")
public class StudentController {

    /**
     * Student home endpoint - accessible only by STUDENT role
     */
    @GetMapping("/home")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Map<String, Object>> studentHome() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Welcome to Student Dashboard");
        response.put("role", "STUDENT");
        response.put("access", "Student portal access");
        return ResponseEntity.ok(response);
    }
}

