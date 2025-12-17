package com.offket.crm.dto.auth;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private Long id;
    private String username;
    private String email;
    private String token;
    private String refreshToken;
    private Set<String> roles;
    private String registrationCode; // Registration code for admins
    private Boolean emailNotRegistered; // True if email is not registered in system
}