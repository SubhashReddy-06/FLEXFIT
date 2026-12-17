package com.flexfit.service;

import com.flexfit.dto.AuthResponse;
import com.flexfit.dto.LoginRequest;
import com.flexfit.dto.RegisterRequest;
import com.flexfit.dto.UserResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    UserResponse getCurrentUser(String email);
}
