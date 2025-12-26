package com.college.portal.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssignStudentToClassRequest {
    @NotNull(message = "Class ID is required")
    private Long classId;

    @NotNull(message = "Student IDs are required")
    private List<Long> studentIds;
}

