package com.college.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for face registration response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FaceRegistrationResponse {
    private Long faceDataId;
    private Long studentId;
    private String studentRollNo;
    private Long registeredByFacultyId;
    private LocalDateTime registeredAt;
    private String message;
}

