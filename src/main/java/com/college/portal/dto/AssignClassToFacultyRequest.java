package com.college.portal.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssignClassToFacultyRequest {
    @NotNull(message = "Faculty ID is required")
    private Long facultyId;

    @NotNull(message = "Class IDs are required")
    private List<Long> classIds;
}

