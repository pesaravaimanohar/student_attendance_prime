package com.college.portal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for face registration request
 * Face image is sent as base64 encoded string
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FaceRegistrationRequest {
    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotBlank(message = "Face image is required")
    private String faceImage; // Base64 encoded image
}

