package com.offket.crm.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ResetPasswordRequest {
    
    @Email
    @NotBlank
    private String email;
    
    @NotBlank
    @Pattern(regexp = "^\\d{6}$", message = "Verification code must be 6 digits")
    private String code;
    
    @NotBlank
    private String newPassword;
}

