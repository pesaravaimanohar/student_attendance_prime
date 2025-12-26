package com.college.portal.repository;

import com.college.portal.entity.AttendanceRecord;
import com.college.portal.entity.AttendanceSession;
import com.college.portal.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {
    Optional<AttendanceRecord> findBySessionAndStudent(AttendanceSession session, Student student);
    boolean existsBySessionAndStudent(AttendanceSession session, Student student);
    List<AttendanceRecord> findBySession(AttendanceSession session);
    List<AttendanceRecord> findByStudent(Student student);
}
