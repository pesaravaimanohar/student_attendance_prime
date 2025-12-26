package com.college.portal.repository;

import com.college.portal.entity.Faculty;
import com.college.portal.entity.FacultyAttendanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FacultyAttendanceRecordRepository extends JpaRepository<FacultyAttendanceRecord, Long> {
    Optional<FacultyAttendanceRecord> findByFacultyAndDateBetween(Faculty faculty, LocalDateTime start, LocalDateTime end);
    List<FacultyAttendanceRecord> findByFaculty(Faculty faculty);
    boolean existsByFacultyAndDateBetween(Faculty faculty, LocalDateTime start, LocalDateTime end);
}

