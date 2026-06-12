package com.example.internshippoc.service.serviceImpl;


import com.example.internshippoc.dto.StudentRequest;
import com.example.internshippoc.dto.StudentUpdateRequest;
import com.example.internshippoc.exception.DuplicateEmailException;
import com.example.internshippoc.exception.ResourceNotFoundException;
import com.example.internshippoc.exception.UnauthorizedAccessException;
import com.example.internshippoc.model.Student;
import com.example.internshippoc.model.User;
import com.example.internshippoc.repository.StudentRepository;
import com.example.internshippoc.repository.AuthRepository;
import com.example.internshippoc.service.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final AuthRepository userRepository;

    private String generateStudentId() {
        // Fix: Querying against the updated Student repository tracking field 'stuId'
        Student lastStudent = studentRepository.findTopByOrderByStudentIdDesc().orElse(null);
        if (lastStudent == null) {
            return "STU001";
        }
        int num = Integer.parseInt(lastStudent.getStudentId().substring(3));
        return String.format("STU%03d", num + 1);
    }

    @Override
    public Student createStudent(StudentRequest stu, String email) {
        String safeEmail = email.trim().toLowerCase();

        if (studentRepository.existsByEmail(safeEmail)) {
            throw new DuplicateEmailException(
                    "Profile Restriction: You already have a student profile.");
        }


        Student student = Student.builder()
                .studentId(generateStudentId())
                .name(stu.getName().trim())
                .phone(stu.getPhone().trim())
                .email(safeEmail)
                .createdAt(LocalDateTime.now()) // Set only ONCE here
                .updatedAt(LocalDateTime.now())
                .build();

        return studentRepository.save(student);
    }

    @Override
    @Transactional
    public Student updateStudent(String id, StudentUpdateRequest dto, String email) {
        // 1. Fetch existing data
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found." +id));

        // 2. Validate ownership (FIXED: Added security filter block back)
        if ( !student.getEmail().equalsIgnoreCase(email)) {
            throw new UnauthorizedAccessException("Unauthorized: You do not own this profile.");
        }

        String oldEmail = student.getEmail();

        // 3. Partial Update: Name
        if (dto.getName() != null && !dto.getName().trim().isEmpty()) {
            student.setName(dto.getName().trim());
        }

        // 4. Partial Update: Phone
        if (dto.getPhone() != null && !dto.getPhone().trim().isEmpty()) {
            student.setPhone(dto.getPhone().trim());
        }

        // 5. SECURE EMAIL UPDATE & SYNC LOOP
        if (dto.getEmail() != null && !dto.getEmail().trim().isEmpty()) {
            String newEmail = dto.getEmail().trim().toLowerCase();

            if (!oldEmail.equalsIgnoreCase(newEmail)) {

                if (studentRepository.existsByEmail(newEmail) || userRepository.existsByEmail(newEmail)) {
                    throw new DuplicateEmailException("Email conflict: This email is already claimed by another user.");
                }

                // Update core authentication credentials table
                User connectedUser = userRepository.findByEmail(oldEmail).orElse(null);
                if (connectedUser != null) {
                    connectedUser.setEmail(newEmail);
                    userRepository.save(connectedUser);
                }

                // FIX: Update the actual target fields on the current student document
                student.setEmail(newEmail);

            }
        }

        // FIX: Removed student.setCreatedAt(LocalDateTime.now()) from here to preserve history
        student.setUpdatedAt(LocalDateTime.now());
        return studentRepository.save(student);
    }


    @Override
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    @Override
    public Student getStudentById(String id, String email) {
        // Negative Scenario: Record not found (404 Not Found)
        Student stu = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found with ID: " + id));

        return stu;
    }



    @Override
    @Transactional
    public void deleteStudent(String id, String email) {
        // Negative Scenario: Record not found (404 Not Found)
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found."));

        if (!student.getEmail().equalsIgnoreCase(email)) {
            throw new UnauthorizedAccessException(
                    "Unauthorized: You do not own this profile.");
        }

        // Safe cascade delete
        userRepository.findByEmail(student.getEmail()).ifPresent(userRepository::delete);
        studentRepository.delete(student);
    }

    @Override
    @Transactional
    public void deleteStudents(List<String> ids) {

        List<Student> students = studentRepository.findAllById(ids);

        if (students.isEmpty()) {
            throw new ResourceNotFoundException("No student profiles found.");
        }

        if (students.size() != ids.size()) {
            throw new ResourceNotFoundException(
                    "One or more student profiles not found.");
        }

        for (Student student : students) {
            userRepository.findByEmail(student.getEmail())
                    .ifPresent(userRepository::delete);
        }

        studentRepository.deleteAll(students);
    }
}