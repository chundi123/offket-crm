package com.offket.crm.controller;

import com.offket.crm.dto.auth.LoginRequest;
import com.offket.crm.dto.auth.LogoutRequest;
import com.offket.crm.dto.auth.RegisterRequest;
import com.offket.crm.dto.auth.AuthResponse;
import com.offket.crm.dto.auth.RefreshTokenRequest;
import com.offket.crm.dto.auth.VerificationCodeRequest;
import com.offket.crm.dto.auth.VerifyCodeRequest;
import com.offket.crm.dto.auth.ResetPasswordRequest;
import com.offket.crm.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173", "http://127.0.0.1:3000", "http://127.0.0.1:5173"}, allowCredentials = "true")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // REGISTER
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(201).body(response);
    }

    // LOGIN
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }
    
    // REFRESH TOKEN
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        AuthResponse response = authService.refreshToken(request);
        return ResponseEntity.ok(response);
    }
    
    // LOGOUT
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@Valid @RequestBody LogoutRequest request) {
        authService.logout(request.getToken());
        return ResponseEntity.ok().build();
    }
    
    // SEND VERIFICATION CODE (for registration)
    @PostMapping("/send-verification-code")
    public ResponseEntity<?> sendVerificationCode(@Valid @RequestBody VerificationCodeRequest request) {
        authService.sendVerificationCode(request);
        return ResponseEntity.ok().build();
    }
    
    // VERIFY CODE (for registration)
    @PostMapping("/verify-code")
    public ResponseEntity<Map<String, Object>> verifyCode(@Valid @RequestBody VerifyCodeRequest request) {
        boolean isValid = authService.verifyCode(request);
        Map<String, Object> response = new java.util.HashMap<>();
        response.put("verified", isValid);
        if (isValid) {
            response.put("message", "Email verified successfully");
        } else {
            response.put("message", "Invalid or expired verification code");
        }
        return ResponseEntity.ok(response);
    }
    
    // FORGOT PASSWORD - SEND CODE
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody VerificationCodeRequest request) {
        authService.sendPasswordResetCode(request);
        return ResponseEntity.ok().build();
    }
    
    // VERIFY PASSWORD RESET CODE
    @PostMapping("/verify-password-reset-code")
    public ResponseEntity<Map<String, Object>> verifyPasswordResetCode(@Valid @RequestBody VerifyCodeRequest request) {
        boolean isValid = authService.verifyPasswordResetCode(request);
        Map<String, Object> response = new java.util.HashMap<>();
        response.put("verified", isValid);
        if (isValid) {
            response.put("message", "Code verified successfully");
        } else {
            response.put("message", "Invalid or expired verification code");
        }
        return ResponseEntity.ok(response);
    }
    
    // RESET PASSWORD
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseEntity.ok().build();
    }
}