package com.college.portal.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Mapping between Faculty and Subject
 */
@Entity
@Table(name = "faculty_subject_mapping", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"faculty_id", "subject_id"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FacultySubjectMapping {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "faculty_id", nullable = false)
    private Faculty faculty;

    @ManyToOne
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;
}

