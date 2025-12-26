package com.college.portal.repository;

import com.college.portal.entity.Class;
import com.college.portal.entity.Faculty;
import com.college.portal.entity.FacultyClassMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FacultyClassMappingRepository extends JpaRepository<FacultyClassMapping, Long> {
    Optional<FacultyClassMapping> findByFacultyAndClassEntity(Faculty faculty, Class classEntity);
    List<FacultyClassMapping> findByFaculty(Faculty faculty);
    List<FacultyClassMapping> findByClassEntity(Class classEntity);
    boolean existsByFacultyAndClassEntity(Faculty faculty, Class classEntity);
}

