package com.offket.authservice.service;

import com.offket.authservice.dto.AuthResponse;
import com.offket.authservice.dto.LoginRequest;
import com.offket.authservice.dto.LogoutRequest;
import com.offket.authservice.dto.RefreshTokenRequest;
import com.offket.authservice.dto.RegisterRequest;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refresh(RefreshTokenRequest request);

    void logout(LogoutRequest request);
}

