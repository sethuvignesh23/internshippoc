package com.example.internshippoc.repository;

import com.example.internshippoc.model.Student;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;


import java.util.Optional;

@Repository
public interface StudentRepository extends MongoRepository<Student, String> {
    Optional<Student> findTopByOrderByStudentIdDesc();
    boolean existsByEmail(String email);
}