package com.college.portal.repository;

import com.college.portal.entity.AttendanceSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceSessionRepository extends JpaRepository<AttendanceSession, Long> {
    Optional<AttendanceSession> findBySessionId(String sessionId);
    Optional<AttendanceSession> findByQrToken(String qrToken);
    List<AttendanceSession> findByFacultyIdAndIsActiveTrue(Long facultyId);
    List<AttendanceSession> findByClassEntity_ClassIdAndIsActiveTrue(Long classId);
    List<AttendanceSession> findByIsActiveTrueAndExpiresAtAfter(LocalDateTime now);
}
