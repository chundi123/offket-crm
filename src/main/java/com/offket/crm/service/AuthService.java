package com.offket.crm.service;

import com.offket.crm.dto.auth.LoginRequest;
import com.offket.crm.dto.auth.RegisterRequest;
import com.offket.crm.dto.auth.AuthResponse;
import com.offket.crm.dto.auth.RefreshTokenRequest;
import com.offket.crm.dto.auth.VerificationCodeRequest;
import com.offket.crm.dto.auth.VerifyCodeRequest;
import com.offket.crm.dto.auth.ResetPasswordRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest registerRequest);
    AuthResponse login(LoginRequest loginRequest);
    AuthResponse refreshToken(RefreshTokenRequest refreshTokenRequest);
    void logout(String token);
    
    // Email Verification
    void sendVerificationCode(VerificationCodeRequest request);
    boolean verifyCode(VerifyCodeRequest request);
    
    // Password Reset
    void sendPasswordResetCode(VerificationCodeRequest request);
    boolean verifyPasswordResetCode(VerifyCodeRequest request);
    void resetPassword(ResetPasswordRequest request);
}