package com.college.portal.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssignSubjectRequest {
    @NotNull(message = "Faculty ID is required")
    private Long facultyId;

    @NotNull(message = "Subject IDs are required")
    private List<Long> subjectIds;
}
