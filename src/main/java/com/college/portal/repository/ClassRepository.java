package com.college.portal.repository;

import com.college.portal.entity.Class;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClassRepository extends JpaRepository<Class, Long> {
    Optional<Class> findByClassNameAndAcademicYearAndBranch(String className, String academicYear, String branch);
    boolean existsByClassNameAndAcademicYearAndBranch(String className, String academicYear, String branch);
}
