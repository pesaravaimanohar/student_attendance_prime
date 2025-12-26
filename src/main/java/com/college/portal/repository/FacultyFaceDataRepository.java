package com.college.portal.repository;

import com.college.portal.entity.Faculty;
import com.college.portal.entity.FacultyFaceData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FacultyFaceDataRepository extends JpaRepository<FacultyFaceData, Long> {
    Optional<FacultyFaceData> findByFaculty(Faculty faculty);
    Optional<FacultyFaceData> findByFacultyId(Long facultyId);
    boolean existsByFacultyId(Long facultyId);
}

