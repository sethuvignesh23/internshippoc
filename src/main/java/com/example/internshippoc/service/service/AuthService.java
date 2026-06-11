package com.example.internshippoc.service.service;

import com.example.internshippoc.dto.LogIn;
import com.example.internshippoc.dto.Register;

public interface AuthService {
    String register(Register dto);
    String login(LogIn dto);
}