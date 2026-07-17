package com.careerhub.service;

import com.careerhub.dto.AuthResponse;
import com.careerhub.dto.LoginRequest;
import com.careerhub.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}
