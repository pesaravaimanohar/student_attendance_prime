package com.college.portal;

import com.college.portal.entity.Admin;
import com.college.portal.entity.Faculty;
import com.college.portal.entity.Student;
import com.college.portal.entity.User;
import com.college.portal.entity.enums.Role;
import com.college.portal.repository.AdminRepository;
import com.college.portal.repository.FacultyRepository;
import com.college.portal.repository.StudentRepository;
import com.college.portal.repository.UserRepository;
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
     * Initialize sample users for testing
     * Admin: admin/admin123
     * Faculty: faculty/faculty123
     * Student: student/student123
     */
    @Bean
    CommandLineRunner initDatabase(
            UserRepository userRepository,
            AdminRepository adminRepository,
            FacultyRepository facultyRepository,
            StudentRepository studentRepository,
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

                Student student = new Student();
                student.setUser(studentUser);
                student.setRollNo("STU001");
                student.setBranch("Computer Science");
                student.setYear(3);
                studentRepository.save(student);
            }
        };
    }
}

