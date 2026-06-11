package com.example.internshippoc.service.service;

import com.example.internshippoc.dto.StudentRequest;
import com.example.internshippoc.dto.StudentUpdateRequest;
import com.example.internshippoc.model.Student;


import java.util.List;

public interface StudentService {

    Student createStudent(StudentRequest dto, String email);

    List<Student> getAllStudents();

    Student getStudentById(String id, String email);

    Student updateStudent(String id, StudentUpdateRequest dto, String email);

    void deleteStudent(String id, String email);

    void deleteStudents(List<String> ids);


}

