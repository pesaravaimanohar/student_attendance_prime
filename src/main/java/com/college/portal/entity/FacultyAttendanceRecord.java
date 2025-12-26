package com.college.portal.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Faculty attendance record
 */
@Entity
@Table(name = "faculty_attendance_records", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"faculty_id", "date"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FacultyAttendanceRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "faculty_id", nullable = false)
    private Faculty faculty;

    @Column(name = "latitude", nullable = false)
    private Double latitude;

    @Column(name = "longitude", nullable = false)
    private Double longitude;

    @Column(name = "face_similarity_score")
    private Double faceSimilarityScore;

    @Column(name = "date", nullable = false)
    private LocalDateTime date;

    @Column(name = "marked_at", nullable = false)
    private LocalDateTime markedAt;
}

