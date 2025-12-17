package com.offket.crm.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OAuthRegistrationRequest {
    // Username will be auto-generated from email, so it's optional
    private String username;
    
    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;
    
    @NotBlank(message = "Role is required")
    private String role; // "ADMIN", "SALE", or "SUPPORT"
    
    private String adminUsername; // Required for SALES/SUPPORT, not needed for ADMIN
    
    private String oauthProvider; // "GOOGLE" or "GITHUB"
    private String oauthProviderId; // Provider's user ID
}

