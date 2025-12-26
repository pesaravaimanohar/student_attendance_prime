package com.college.portal.repository;

import com.college.portal.entity.Faculty;
import com.college.portal.entity.FacultySubjectMapping;
import com.college.portal.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FacultySubjectMappingRepository extends JpaRepository<FacultySubjectMapping, Long> {
    Optional<FacultySubjectMapping> findByFacultyAndSubject(Faculty faculty, Subject subject);
    List<FacultySubjectMapping> findByFaculty(Faculty faculty);
    List<FacultySubjectMapping> findBySubject(Subject subject);
    boolean existsByFacultyAndSubject(Faculty faculty, Subject subject);
}

