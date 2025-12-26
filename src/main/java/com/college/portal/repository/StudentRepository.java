package com.college.portal.repository;

import com.college.portal.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByRollNumberAndClassEntity_ClassId(String rollNumber, Long classId);
    boolean existsByRollNumberAndClassEntity_ClassId(String rollNumber, Long classId);
    Optional<Student> findByUserId(Long userId);
    List<Student> findByClassEntity_ClassId(Long classId);
}
