package com.college.portal.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Class entity representing academic classes (e.g., MCA-1, MCA-2, CSE-3)
 */
@Entity
@Table(name = "classes", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"class_name", "academic_year", "branch"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Class {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long classId;

    @Column(name = "class_name", nullable = false, length = 50)
    private String className; // e.g., "MCA-1", "MCA-2"

    @Column(name = "academic_year", nullable = false, length = 20)
    private String academicYear; // e.g., "2024-2025"

    @Column(name = "branch", nullable = false, length = 50)
    private String branch; // e.g., "MCA", "CSE"
}
