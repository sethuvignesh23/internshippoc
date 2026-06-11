package com.example.internshippoc.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentUpdateRequest {
    private String name;

    @Pattern(regexp = "^[6-9]\\d{9}$",message = "Phone number must be a valid 10-digit Indian mobile number")
    private String phone;

    @Email(message = "Invalid email format")
    private String email;
}