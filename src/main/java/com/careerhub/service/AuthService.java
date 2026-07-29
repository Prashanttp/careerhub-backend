package com.careerhub.service;

import com.careerhub.dto.AuthResponse;
import com.careerhub.dto.LoginRequest;
import com.careerhub.dto.RegisterRequest;

import com.careerhub.dto.TokenRefreshRequest;
import com.careerhub.dto.TokenRefreshResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    TokenRefreshResponse refresh(TokenRefreshRequest request);
}
