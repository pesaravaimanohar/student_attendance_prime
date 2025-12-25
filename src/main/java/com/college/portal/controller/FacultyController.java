package com.college.portal.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Faculty Controller - secured endpoints for FACULTY role only
 */
@RestController
@RequestMapping("/api/faculty")
@CrossOrigin(origins = "*")
public class FacultyController {

    /**
     * Faculty home endpoint - accessible only by FACULTY role
     */
    @GetMapping("/home")
    @PreAuthorize("hasRole('FACULTY')")
    public ResponseEntity<Map<String, Object>> facultyHome() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Welcome to Faculty Dashboard");
        response.put("role", "FACULTY");
        response.put("access", "Faculty management access");
        return ResponseEntity.ok(response);
    }
}

