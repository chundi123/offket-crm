package com.offket.crm.service;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.time.LocalDateTime;

/**
 * Service for managing email verification codes
 * In production, consider using Redis for distributed systems
 */
@Service
public class VerificationCodeService {
    
    // In-memory store for verification codes
    // Format: email -> {code, expiryTime, type}
    private final Map<String, VerificationCodeData> codeStore = new ConcurrentHashMap<>();
    private static final int CODE_EXPIRY_MINUTES = 10;
    
    private final EmailService emailService;
    
    public VerificationCodeService(EmailService emailService) {
        this.emailService = emailService;
    }
    
    /**
     * Generate and send verification code
     */
    public void generateAndSendCode(String email, String type) {
        try {
            // Generate 6-digit code
            String code = String.format("%06d", (int)(Math.random() * 1000000));
            
            // Store code with expiry
            LocalDateTime expiryTime = LocalDateTime.now().plusMinutes(CODE_EXPIRY_MINUTES);
            codeStore.put(email.toLowerCase(), new VerificationCodeData(code, expiryTime, type));
            
            // Send email
            String subject = type.equals("PASSWORD_RESET") 
                ? "Password Reset Verification Code" 
                : "Email Verification Code";
            String message = String.format(
                "Your verification code is: %s\n\n" +
                "This code will expire in %d minutes.\n" +
                "If you didn't request this code, please ignore this email.",
                code, CODE_EXPIRY_MINUTES
            );
            
            // Email sending is MANDATORY - throw exception if it fails
            emailService.sendSimpleMessage(email, subject, message);
        } catch (Exception e) {
            // If code generation or storage fails, throw exception
            throw new RuntimeException("Failed to generate verification code: " + e.getMessage(), e);
        }
    }
    
    /**
     * Verify code for email
     * For PASSWORD_RESET type, allows code to be used twice:
     * 1. First verification (frontend verification step)
     * 2. Second verification (password reset step)
     */
    public boolean verifyCode(String email, String code, String type) {
        VerificationCodeData data = codeStore.get(email.toLowerCase());
        
        if (data == null) {
            return false;
        }
        
        // Check if expired
        if (LocalDateTime.now().isAfter(data.expiryTime)) {
            codeStore.remove(email.toLowerCase());
            return false;
        }
        
        // Check if code matches and type matches
        if (data.code.equals(code) && data.type.equals(type)) {
            // For PASSWORD_RESET, allow code to be used twice
            if ("PASSWORD_RESET".equals(type)) {
                if (!data.verified) {
                    // First verification - mark as verified but don't remove
                    data.verified = true;
                    return true;
                } else {
                    // Second verification - remove code after this use
                    codeStore.remove(email.toLowerCase());
                    return true;
                }
            } else {
                // For other types (REGISTRATION), remove after first use
                codeStore.remove(email.toLowerCase());
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Check if code exists for email
     */
    public boolean hasCode(String email) {
        VerificationCodeData data = codeStore.get(email.toLowerCase());
        if (data == null) {
            return false;
        }
        
        // Check if expired
        if (LocalDateTime.now().isAfter(data.expiryTime)) {
            codeStore.remove(email.toLowerCase());
            return false;
        }
        
        return true;
    }
    
    /**
     * Clean up expired codes (can be called periodically)
     */
    public void cleanupExpiredCodes() {
        LocalDateTime now = LocalDateTime.now();
        codeStore.entrySet().removeIf(entry -> now.isAfter(entry.getValue().expiryTime));
    }
    
    /**
     * Internal class to store verification code data
     */
    private static class VerificationCodeData {
        String code;
        LocalDateTime expiryTime;
        String type; // "REGISTRATION" or "PASSWORD_RESET"
        boolean verified; // Track if code was verified (for password reset flow)
        
        VerificationCodeData(String code, LocalDateTime expiryTime, String type) {
            this.code = code;
            this.expiryTime = expiryTime;
            this.type = type;
            this.verified = false;
        }
    }
}

