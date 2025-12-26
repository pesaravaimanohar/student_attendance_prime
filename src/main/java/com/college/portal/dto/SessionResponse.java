package com.college.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SessionResponse {
    private Long id;
    private String sessionId;
    private Long classId;
    private String className;
    private String subjectName;
    private String subjectCode;
    private Double latitude;
    private Double longitude;
    private Double allowedRadiusMeters;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Boolean isActive;
    private String qrCodeData; // JSON string for QR code
    private LocalDateTime createdAt;
}

