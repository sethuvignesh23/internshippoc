package com.example.internshippoc.controller;

import com.example.internshippoc.dto.StudentRequest;
import com.example.internshippoc.dto.StudentUpdateRequest;
import com.example.internshippoc.model.Student;
import com.example.internshippoc.service.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @PostMapping
    public ResponseEntity<Student> create(@Valid @RequestBody StudentRequest dto, Principal principal) {
        return ResponseEntity.ok(studentService.createStudent(dto, principal.getName()));
    }

    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        return ResponseEntity.ok(studentService.getAllStudents());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getById(@PathVariable String id, Principal principal) {
        return ResponseEntity.ok(studentService.getStudentById(id, principal.getName()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Student> update(@PathVariable String id, @Valid @RequestBody StudentUpdateRequest dto, Principal principal) {
        return ResponseEntity.ok(studentService.updateStudent(id, dto, principal.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable String id, Principal principal) {
        studentService.deleteStudent(id, principal.getName());
        return ResponseEntity.ok(Map.of("message", "User deleted successfully"));
    }

    @DeleteMapping("/bulk-delete")
    public ResponseEntity<Map<String, String>> deleteStudents(
            @RequestBody List<String> ids) {

        studentService.deleteStudents(ids);

        return ResponseEntity.ok(
                Map.of("message", "Students deleted successfully"));
    }
}