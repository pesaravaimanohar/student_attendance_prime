package com.college.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentResponse {
    private Long id;
    private Long userId;
    private String username;
    private String email;
    private String rollNo;
    private String branch;
    private Integer year;
    private Boolean faceRegistered;
}

