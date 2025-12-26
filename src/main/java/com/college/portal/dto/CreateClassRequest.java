package com.college.portal.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateClassRequest {
    @NotBlank(message = "Class name is required")
    private String className;

    @NotBlank(message = "Academic year is required")
    private String academicYear;

    @NotBlank(message = "Branch is required")
    private String branch;
}
