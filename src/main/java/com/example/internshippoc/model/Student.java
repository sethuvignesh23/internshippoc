package com.example.internshippoc.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "student")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student {
    @Id
    private String id; // MongoDB default ObjectId

    @Indexed(unique = true)
    private String studentId; // Custom formatted ID, e.g., DEP001

    private String name;
    private String phone;

    @Indexed(unique = true)
    private String email; // The primary email address
    private LocalDateTime createdAt; // The user email who created this record
    private LocalDateTime updatedAt;
}