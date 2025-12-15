package com.offket.crm.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * OAuth2 Controller for initiating OAuth2 flows
 */
@RestController
@RequestMapping("/api/auth/oauth2")
public class OAuth2Controller {

    /**
     * Get OAuth2 authorization URL for a provider
     * This endpoint initiates the OAuth2 flow
     */
    @GetMapping("/authorize/{provider}")
    public ResponseEntity<Map<String, String>> authorize(@PathVariable String provider) {
        Map<String, String> response = new HashMap<>();
        
        String providerLower = provider.toLowerCase();
        if ("google".equals(providerLower) || "github".equals(providerLower)) {
            // Spring Security OAuth2 will handle the actual redirect
            // This endpoint is just for documentation/testing
            response.put("message", "Redirecting to " + provider + " OAuth2 login");
            response.put("redirectUrl", "/oauth2/authorization/" + providerLower);
            return ResponseEntity.ok(response);
        } else {
            response.put("error", "Unsupported OAuth2 provider: " + provider);
            return ResponseEntity.badRequest().body(response);
        }
    }
}

