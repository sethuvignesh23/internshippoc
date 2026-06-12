package com.example.internshippoc.service.serviceImpl;

import com.example.internshippoc.config.JwtService;
import com.example.internshippoc.dto.LogIn;
import com.example.internshippoc.dto.Register;
import com.example.internshippoc.exception.*;
import com.example.internshippoc.model.User;
import com.example.internshippoc.repository.AuthRepository;
import com.example.internshippoc.service.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthRepository authRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    private String generateUserId() {
        User lastUser = authRepository.findTopByOrderByUserIdDesc().orElse(null);
        if (lastUser == null) {
            return "USR001";
        }
        int num = Integer.parseInt(lastUser.getUserId().substring(3));
        return String.format("USR%03d", num + 1);
    }

    @Override
    public String register(Register dto) {
        String email = dto.getEmail().trim().toLowerCase();

        if (authRepository.existsByEmail(email)) {
            throw new DuplicateEmailException("Email already registered");
        }

        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new PasswordMismatchException("Password mismatch");
        }

        User user = User.builder()
                .userId(generateUserId())
                .email(email)
                .password(passwordEncoder.encode(dto.getPassword()))
                .role("STUDENT") // Anyone registering dynamically is default labeled as STUDENT
                .build();

        authRepository.save(user);
        return "User Registered Successfully";
    }

    @Override
    public String login(LogIn dto) {
        String email = dto.getEmail().trim().toLowerCase();

        User user = authRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid Email"));

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid Password");
        }

        return jwtService.generateToken(user.getEmail());
    }
}