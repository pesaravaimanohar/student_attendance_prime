package com.college.portal.service;

import com.college.portal.dto.*;
import com.college.portal.entity.*;
import com.college.portal.entity.Class;
import com.college.portal.entity.enums.Role;
import com.college.portal.repository.*;
import com.college.portal.service.exception.FaceRecognitionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Admin service for managing classes, students, faculty, and assignments
 */
@Service
public class AdminService {

    @Autowired
    private ClassRepository classRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private FacultyRepository facultyRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FacultySubjectMappingRepository facultySubjectMappingRepository;

    @Autowired
    private FacultyClassMappingRepository facultyClassMappingRepository;

    @Autowired
    private FacultyFaceDataRepository facultyFaceDataRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private FaceRecognitionService faceRecognitionService;

    // ========== CLASS MANAGEMENT ==========

    @Transactional
    public Class createClass(CreateClassRequest request) {
        // Check if class already exists
        if (classRepository.existsByClassNameAndAcademicYearAndBranch(
                request.getClassName(), request.getAcademicYear(), request.getBranch())) {
            throw new IllegalArgumentException(
                String.format("Class %s already exists for academic year %s in branch %s",
                    request.getClassName(), request.getAcademicYear(), request.getBranch()));
        }

        com.college.portal.entity.Class classEntity = new com.college.portal.entity.Class();
        classEntity.setClassName(request.getClassName());
        classEntity.setAcademicYear(request.getAcademicYear());
        classEntity.setBranch(request.getBranch());

        return classRepository.save(classEntity);
    }

    public List<Class> getAllClasses() {
        return classRepository.findAll();
    }

    // ========== STUDENT MANAGEMENT ==========

    @Transactional
    public Student createStudent(CreateStudentRequest request) {
        // Validate class exists
        com.college.portal.entity.Class classEntity = classRepository.findById(request.getClassId())
                .orElseThrow(() -> new IllegalArgumentException("Class not found"));

        // Check if roll number already exists in this class
        if (studentRepository.existsByRollNumberAndClassEntity_ClassId(
                request.getRollNumber(), request.getClassId())) {
            throw new IllegalArgumentException(
                String.format("Roll number %s already exists in class %s",
                    request.getRollNumber(), classEntity.getClassName()));
        }

        // Check if username/email already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        // Create user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.STUDENT);
        user.setEnabled(true);
        user.setCreatedAt(LocalDateTime.now());
        user = userRepository.save(user);

        // Create student
        Student student = new Student();
        student.setUser(user);
        student.setRollNumber(request.getRollNumber());
        student.setName(request.getName());
        student.setEmail(request.getEmail());
        student.setClassEntity(classEntity);

        return studentRepository.save(student);
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public List<Student> getStudentsByClass(Long classId) {
        return studentRepository.findByClassEntity_ClassId(classId);
    }

    // ========== FACULTY MANAGEMENT ==========

    @Transactional
    public Faculty createFaculty(CreateFacultyRequest request) {
        // Check if employee ID already exists
        if (facultyRepository.existsByEmployeeId(request.getEmployeeId())) {
            throw new IllegalArgumentException("Employee ID already exists");
        }

        // Check if username/email already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        // Create user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.FACULTY);
        user.setEnabled(true);
        user.setCreatedAt(LocalDateTime.now());
        user = userRepository.save(user);

        // Create faculty
        Faculty faculty = new Faculty();
        faculty.setUser(user);
        faculty.setEmployeeId(request.getEmployeeId());
        faculty.setName(request.getName());
        faculty.setEmail(request.getEmail());
        faculty.setDepartment(request.getDepartment());

        return facultyRepository.save(faculty);
    }

    @Transactional
    public void deleteFaculty(Long facultyId) {
        Faculty faculty = facultyRepository.findById(facultyId)
                .orElseThrow(() -> new IllegalArgumentException("Faculty not found"));

        // Delete related mappings
        List<FacultySubjectMapping> existingSubjectMappings = facultySubjectMappingRepository.findByFaculty(faculty);
        for (FacultySubjectMapping mapping : existingSubjectMappings) {
            facultySubjectMappingRepository.delete(mapping);
        }
        
        List<FacultyClassMapping> existingClassMappings = facultyClassMappingRepository.findByFaculty(faculty);
        for (FacultyClassMapping mapping : existingClassMappings) {
            facultyClassMappingRepository.delete(mapping);
        }

        // Delete faculty face data if exists
        facultyFaceDataRepository.findByFaculty(faculty).ifPresent(facultyFaceDataRepository::delete);

        // Delete faculty and user
        facultyRepository.delete(faculty);
        userRepository.delete(faculty.getUser());
    }

    // ========== SUBJECT ASSIGNMENT ==========

    @Transactional
    public void assignSubjectsToFaculty(AssignSubjectRequest request) {
        Faculty faculty = facultyRepository.findById(request.getFacultyId())
                .orElseThrow(() -> new IllegalArgumentException("Faculty not found"));

        // Remove existing assignments
        facultySubjectMappingRepository.findByFaculty(faculty)
                .forEach(facultySubjectMappingRepository::delete);

        // Add new assignments
        for (Long subjectId : request.getSubjectIds()) {
            Subject subject = subjectRepository.findById(subjectId)
                    .orElseThrow(() -> new IllegalArgumentException("Subject not found: " + subjectId));

            if (!facultySubjectMappingRepository.existsByFacultyAndSubject(faculty, subject)) {
                FacultySubjectMapping mapping = new FacultySubjectMapping();
                mapping.setFaculty(faculty);
                mapping.setSubject(subject);
                facultySubjectMappingRepository.save(mapping);
            }
        }
    }

    // ========== CLASS ASSIGNMENT ==========

    @Transactional
    public void assignClassesToFaculty(AssignClassRequest request) {
        Faculty faculty = facultyRepository.findById(request.getFacultyId())
                .orElseThrow(() -> new IllegalArgumentException("Faculty not found"));

        // Remove existing assignments
        List<FacultyClassMapping> existingMappings = facultyClassMappingRepository.findByFaculty(faculty);
        for (FacultyClassMapping mapping : existingMappings) {
            facultyClassMappingRepository.delete(mapping);
        }

        // Add new assignments
        for (Long classId : request.getClassIds()) {
            com.college.portal.entity.Class classEntity = classRepository.findById(classId)
                    .orElseThrow(() -> new IllegalArgumentException("Class not found: " + classId));

            if (!facultyClassMappingRepository.existsByFacultyAndClassEntity(faculty, classEntity)) {
                FacultyClassMapping mapping = new FacultyClassMapping();
                mapping.setFaculty(faculty);
                mapping.setClassEntity(classEntity);
                facultyClassMappingRepository.save(mapping);
            }
        }
    }

    // ========== FACULTY FACE REGISTRATION ==========

    @Transactional
    public FacultyFaceData registerFacultyFace(Long facultyId, String faceImageBase64) 
            throws FaceRecognitionException {
        Faculty faculty = facultyRepository.findById(facultyId)
                .orElseThrow(() -> new IllegalArgumentException("Faculty not found"));

        // Check if already registered
        if (facultyFaceDataRepository.existsByFacultyId(facultyId)) {
            throw new IllegalArgumentException("Face already registered for this faculty");
        }

        // Decode and extract embedding
        byte[] imageBytes = java.util.Base64.getDecoder().decode(faceImageBase64);
        String faceEmbedding = faceRecognitionService.extractFaceEmbedding(imageBytes);

        // Save face data
        FacultyFaceData faceData = new FacultyFaceData();
        faceData.setFaculty(faculty);
        faceData.setFaceEmbedding(faceEmbedding);
        faceData.setRegisteredAt(LocalDateTime.now());

        return facultyFaceDataRepository.save(faceData);
    }

    // ========== SUBJECT MANAGEMENT ==========

    @Transactional
    public Subject createSubject(CreateSubjectRequest request) {
        // Check if subject code already exists
        if (subjectRepository.existsByCode(request.getCode())) {
            throw new IllegalArgumentException("Subject code already exists: " + request.getCode());
        }

        Subject subject = new Subject();
        subject.setCode(request.getCode());
        subject.setName(request.getName());
        subject.setDescription(request.getDescription());

        return subjectRepository.save(subject);
    }

    public List<Subject> getAllSubjects() {
        return subjectRepository.findAll();
    }
}

