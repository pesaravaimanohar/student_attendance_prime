package com.college.portal.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StartAttendanceSessionRequest {
    @NotNull(message = "Class ID is required")
    private Long classId;

    @NotNull(message = "Subject ID is required")
    private Long subjectId;

    @NotNull(message = "Expiry seconds is required")
    private Integer expirySeconds; // QR code expiry in seconds

    private Double latitude; // Optional location
    private Double longitude;
    private Double allowedRadiusMeters = 50.0;
}

