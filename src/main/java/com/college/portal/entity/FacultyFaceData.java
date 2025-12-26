package com.college.portal.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Faculty face data - stores face embeddings only (not raw images)
 */
@Entity
@Table(name = "faculty_face_data", uniqueConstraints = {
    @UniqueConstraint(columnNames = "faculty_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FacultyFaceData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "faculty_id", nullable = false, unique = true)
    private Faculty faculty;

    @Column(name = "face_embedding", nullable = false, columnDefinition = "TEXT")
    private String faceEmbedding; // JSON array of floats

    @Column(name = "registered_at", nullable = false)
    private LocalDateTime registeredAt;
}

