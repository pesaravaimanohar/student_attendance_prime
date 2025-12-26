package com.college.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for attendance marking response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MarkAttendanceResponse {
    private Long attendanceRecordId;
    private String sessionId;
    private Long studentId;
    private String studentRollNo;
    private Double faceSimilarityScore;
    private LocalDateTime markedAt;
    private String markedBy;
    private String message;
}

