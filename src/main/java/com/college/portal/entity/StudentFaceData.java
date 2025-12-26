package com.college.portal.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Student face data - stores face embeddings only (not raw images)
 */
@Entity
@Table(name = "student_face_data", uniqueConstraints = {
    @UniqueConstraint(columnNames = "student_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentFaceData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "student_id", nullable = false, unique = true)
    private Student student;

    @Column(name = "face_embedding", nullable = false, columnDefinition = "TEXT")
    private String faceEmbedding; // JSON array of floats

    @ManyToOne
    @JoinColumn(name = "registered_by_faculty_id", nullable = false)
    private Faculty registeredBy;

    @Column(name = "registered_at", nullable = false)
    private LocalDateTime registeredAt;
}
