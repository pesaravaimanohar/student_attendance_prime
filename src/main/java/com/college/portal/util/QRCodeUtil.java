package com.college.portal.util;

import com.college.portal.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for QR code generation and validation
 * Uses JWT for signed tokens with expiration
 */
@Component
public class QRCodeUtil {

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Generate signed QR token for attendance session
     * Token expires after specified seconds
     */
    public String generateQRToken(String sessionId, Long classId, Long subjectId, int expirySeconds) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("sessionId", sessionId);
        claims.put("classId", classId);
        claims.put("subjectId", subjectId);
        claims.put("type", "attendance_qr");
        
        // Generate token with short expiration
        return jwtUtil.generateTokenWithClaims("qr-system", claims, expirySeconds * 1000L);
    }

    /**
     * Validate QR token
     * Returns true if token is valid and not expired
     */
    public boolean validateQRToken(String token) {
        try {
            return jwtUtil.validateToken(token, "qr-system");
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Extract session ID from QR token
     */
    public String getSessionIdFromToken(String token) {
        try {
            return jwtUtil.getClaimFromToken(token, "sessionId", String.class);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Extract class ID from QR token
     */
    public Long getClassIdFromToken(String token) {
        try {
            return jwtUtil.getClaimFromToken(token, "classId", Long.class);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Extract subject ID from QR token
     */
    public Long getSubjectIdFromToken(String token) {
        try {
            return jwtUtil.getClaimFromToken(token, "subjectId", Long.class);
        } catch (Exception e) {
            return null;
        }
    }
}

