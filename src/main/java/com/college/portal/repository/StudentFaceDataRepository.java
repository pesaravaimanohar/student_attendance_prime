package com.college.portal.repository;

import com.college.portal.entity.Student;
import com.college.portal.entity.StudentFaceData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentFaceDataRepository extends JpaRepository<StudentFaceData, Long> {
    Optional<StudentFaceData> findByStudent(Student student);
    Optional<StudentFaceData> findByStudentId(Long studentId);
    boolean existsByStudentId(Long studentId);
}
