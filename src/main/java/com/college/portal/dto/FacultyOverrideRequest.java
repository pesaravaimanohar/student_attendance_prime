package com.college.portal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for faculty override attendance request
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FacultyOverrideRequest {
    @NotBlank(message = "Session ID is required")
    private String sessionId;

    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotBlank(message = "Face image is required")
    private String faceImage; // Base64 encoded image

    private String overrideReason; // Optional reason for override
}

