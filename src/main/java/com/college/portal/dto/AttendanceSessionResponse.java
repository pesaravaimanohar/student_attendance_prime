package com.college.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceSessionResponse {
    private Long id;
    private String sessionId;
    private Long classId;
    private String className;
    private Long subjectId;
    private String subjectCode;
    private String subjectName;
    private String qrToken;
    private String qrCodeData; // Base64 QR code image or JSON
    private LocalDateTime expiresAt;
    private Boolean isActive;
    private LocalDateTime createdAt;
}

