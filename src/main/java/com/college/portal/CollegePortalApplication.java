package com.college.portal;

import com.college.portal.entity.*;
import com.college.portal.entity.enums.Role;
import com.college.portal.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@SpringBootApplication
public class CollegePortalApplication {

    public static void main(String[] args) {
        SpringApplication.run(CollegePortalApplication.class, args);
    }

    /**
     * Initialize sample data for testing
     */
    @Bean
    CommandLineRunner initDatabase(
            UserRepository userRepository,
            AdminRepository adminRepository,
            FacultyRepository facultyRepository,
            StudentRepository studentRepository,
            ClassRepository classRepository,
            SubjectRepository subjectRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            // Create Admin User
            if (!userRepository.existsByUsername("admin")) {
                User adminUser = new User();
                adminUser.setUsername("admin");
                adminUser.setEmail("admin@college.edu");
                adminUser.setPassword(passwordEncoder.encode("admin123"));
                adminUser.setRole(Role.ADMIN);
                adminUser.setEnabled(true);
                adminUser.setCreatedAt(LocalDateTime.now());
                adminUser = userRepository.save(adminUser);

                Admin admin = new Admin();
                admin.setUser(adminUser);
                adminRepository.save(admin);
            }

            // Create Faculty User
            if (!userRepository.existsByUsername("faculty")) {
                User facultyUser = new User();
                facultyUser.setUsername("faculty");
                facultyUser.setEmail("faculty@college.edu");
                facultyUser.setPassword(passwordEncoder.encode("faculty123"));
                facultyUser.setRole(Role.FACULTY);
                facultyUser.setEnabled(true);
                facultyUser.setCreatedAt(LocalDateTime.now());
                facultyUser = userRepository.save(facultyUser);

                Faculty faculty = new Faculty();
                faculty.setUser(facultyUser);
                faculty.setEmployeeId("EMP001");
                faculty.setName("Dr. John Smith");
                faculty.setEmail("faculty@college.edu");
                faculty.setDepartment("Computer Science");
                facultyRepository.save(faculty);
            }

            // Create Student User
            if (!userRepository.existsByUsername("student")) {
                User studentUser = new User();
                studentUser.setUsername("student");
                studentUser.setEmail("student@college.edu");
                studentUser.setPassword(passwordEncoder.encode("student123"));
                studentUser.setRole(Role.STUDENT);
                studentUser.setEnabled(true);
                studentUser.setCreatedAt(LocalDateTime.now());
                studentUser = userRepository.save(studentUser);

                // Create sample class first
                com.college.portal.entity.Class classEntity = new com.college.portal.entity.Class();
                classEntity.setClassName("MCA-1");
                classEntity.setAcademicYear("2024-2025");
                classEntity.setBranch("MCA");
                classEntity = classRepository.save(classEntity);

                Student student = new Student();
                student.setUser(studentUser);
                student.setRollNumber("MCA001");
                student.setName("Alice Johnson");
                student.setEmail("student@college.edu");
                student.setClassEntity(classEntity);
                studentRepository.save(student);
            }

            // Create sample subject
            if (!subjectRepository.existsByCode("CS101")) {
                Subject subject = new Subject();
                subject.setCode("CS101");
                subject.setName("Data Structures");
                subject.setDescription("Introduction to data structures and algorithms");
                subjectRepository.save(subject);
            }
        };
    }
}
