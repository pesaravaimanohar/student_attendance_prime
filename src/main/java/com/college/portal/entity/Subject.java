package com.college.portal.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Subject entity
 */
@Entity
@Table(name = "subjects", uniqueConstraints = {
    @UniqueConstraint(columnNames = "code")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Subject {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code; // e.g., "CS101"

    @Column(name = "name", nullable = false, length = 200)
    private String name; // e.g., "Data Structures"

    @Column(name = "description", length = 500)
    private String description;
}
