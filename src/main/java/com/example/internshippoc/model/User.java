package com.example.internshippoc.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    private String id;

    @Indexed(unique = true)
    private String userId; // Format: USR001, USR002, etc.

    private String name;
    private String role; // "ADMIN" or "STUDENT"

    @Indexed(unique = true)
    private String email;

    private String password;
}
