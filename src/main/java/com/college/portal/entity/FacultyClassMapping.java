package com.college.portal.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Mapping between Faculty and Class
 */
@Entity
@Table(name = "faculty_class_mapping", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"faculty_id", "class_id"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FacultyClassMapping {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "faculty_id", nullable = false)
    private Faculty faculty;

    @ManyToOne
    @JoinColumn(name = "class_id", nullable = false)
    private com.college.portal.entity.Class classEntity;
}

