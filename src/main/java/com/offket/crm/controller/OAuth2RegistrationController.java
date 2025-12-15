package com.offket.crm.controller;

import com.offket.crm.dto.auth.AuthResponse;
import com.offket.crm.dto.auth.OAuthRegistrationRequest;
import com.offket.crm.service.OAuth2Service;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/oauth2")
@Tag(name = "OAuth2 Registration", description = "Complete OAuth2 user registration")
public class OAuth2RegistrationController {

    @Autowired
    private OAuth2Service oauth2Service;

    @PostMapping("/complete-registration")
    @Operation(summary = "Complete OAuth2 registration", 
               description = "Complete user registration after OAuth authentication by providing username, password, and role")
    public ResponseEntity<AuthResponse> completeRegistration(
            @Valid @RequestBody OAuthRegistrationRequest request) {
        
        AuthResponse response = oauth2Service.completeOAuthRegistration(request);
        return ResponseEntity.ok(response);
    }
}

