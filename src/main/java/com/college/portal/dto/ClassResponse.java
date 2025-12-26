package com.college.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClassResponse {
    private Long id;
    private String name;
    private Long subjectId;
    private String subjectCode;
    private String subjectName;
    private Integer studentCount;
    private Integer facultyCount;
}

