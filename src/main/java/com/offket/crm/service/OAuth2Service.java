package com.offket.crm.service;

import com.offket.crm.dto.auth.AuthResponse;
import com.offket.crm.dto.auth.OAuthRegistrationRequest;
import org.springframework.security.oauth2.core.user.OAuth2User;

public interface OAuth2Service {
    /**
     * Process OAuth2 user after successful authentication
     * Creates new user or links to existing user
     */
    AuthResponse processOAuth2User(String provider, OAuth2User oauth2User);
    
    /**
     * Get OAuth2 authorization URL for a provider
     */
    String getAuthorizationUrl(String provider);
    
    /**
     * Complete OAuth2 registration by providing username, password, and role
     */
    AuthResponse completeOAuthRegistration(OAuthRegistrationRequest request);
    
    /**
     * Check if OAuth user needs to complete registration
     */
    boolean isOAuthUserPendingRegistration(String provider, String providerId);
}

