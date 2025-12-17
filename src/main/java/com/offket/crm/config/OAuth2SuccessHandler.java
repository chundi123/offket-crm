package com.offket.crm.config;

import com.offket.crm.service.OAuth2Service;
import com.offket.crm.dto.auth.AuthResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Handles successful OAuth2 authentication
 * Redirects to frontend with JWT token
 */
@Component
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final OAuth2Service oauth2Service;
    
    // CRITICAL FIX: Use environment variable instead of hardcoded URL
    // In production, set FRONTEND_URL environment variable
    @org.springframework.beans.factory.annotation.Value("${frontend.url:http://localhost:3000}")
    private String frontendUrl;

    public OAuth2SuccessHandler(OAuth2Service oauth2Service) {
        this.oauth2Service = oauth2Service;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, 
                                       HttpServletResponse response,
                                       Authentication authentication) throws IOException, ServletException {
        
        OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
        
        // Determine provider from request URI
        // Spring Security OAuth2 uses /login/oauth2/code/{registrationId}
        String requestURI = request.getRequestURI();
        String provider = "GOOGLE";
        if (requestURI.contains("/code/github") || requestURI.contains("/github")) {
            provider = "GITHUB";
        } else if (requestURI.contains("/code/google") || requestURI.contains("/google")) {
            provider = "GOOGLE";
        }
        
        try {
            // Log OAuth authentication attempt
            String email = getEmail(provider, oauth2User);
            org.slf4j.LoggerFactory.getLogger(OAuth2SuccessHandler.class)
                .info("OAuth2 authentication success - Provider: {}, Email: {}", provider, email);
            
            // Process OAuth2 user and get JWT token
            AuthResponse authResponse = oauth2Service.processOAuth2User(provider, oauth2User);
            
            org.slf4j.LoggerFactory.getLogger(OAuth2SuccessHandler.class)
                .info("OAuth2 processing result - Has token: {}, Has roles: {}, Email not registered: {}", 
                    authResponse.getToken() != null,
                    authResponse.getRoles() != null && !authResponse.getRoles().isEmpty(),
                    authResponse.getEmailNotRegistered());
            
            // Check if registration is pending (no token means registration incomplete)
            if (authResponse.getToken() == null) {
                // Get provider ID for registration completion
                String providerId = getProviderId(provider, oauth2User);
                
                // Use emailNotRegistered flag from AuthResponse
                boolean emailNotRegistered = authResponse.getEmailNotRegistered() != null && 
                                            authResponse.getEmailNotRegistered();
                
                // Redirect to registration completion page with message
                UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(frontendUrl + "/auth/oauth2/complete-registration")
                        .queryParam("userId", authResponse.getId())
                        .queryParam("email", URLEncoder.encode(authResponse.getEmail(), StandardCharsets.UTF_8))
                        .queryParam("username", URLEncoder.encode(authResponse.getUsername() != null ? authResponse.getUsername() : "", StandardCharsets.UTF_8))
                        .queryParam("provider", provider.toLowerCase())
                        .queryParam("providerId", URLEncoder.encode(providerId, StandardCharsets.UTF_8))
                        .queryParam("emailNotRegistered", emailNotRegistered ? "true" : "false");
                
                String redirectUrl = uriBuilder.build().toUriString();
                
                org.slf4j.LoggerFactory.getLogger(OAuth2SuccessHandler.class)
                    .info("Redirecting to registration page: {}", redirectUrl);
                
                getRedirectStrategy().sendRedirect(request, response, redirectUrl);
                return;
            }
            
            // Build redirect URL with token for completed registration
            // Always redirect to callback page - it will handle role-based routing
            org.slf4j.LoggerFactory.getLogger(OAuth2SuccessHandler.class)
                .info("User has token and roles - redirecting to callback. Roles: {}, Frontend URL: {}", 
                    authResponse.getRoles(), frontendUrl);
            
            UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(frontendUrl + "/auth/oauth2/callback")
                    .queryParam("token", authResponse.getToken())
                    .queryParam("refreshToken", authResponse.getRefreshToken() != null ? authResponse.getRefreshToken() : "")
                    .queryParam("userId", authResponse.getId())
                    .queryParam("email", URLEncoder.encode(authResponse.getEmail(), StandardCharsets.UTF_8))
                    .queryParam("username", URLEncoder.encode(authResponse.getUsername(), StandardCharsets.UTF_8))
                    .queryParam("provider", provider.toLowerCase());
            
            // Add roles if available
            if (authResponse.getRoles() != null && !authResponse.getRoles().isEmpty()) {
                String rolesParam = String.join(",", authResponse.getRoles());
                uriBuilder.queryParam("roles", URLEncoder.encode(rolesParam, StandardCharsets.UTF_8));
            }
            
            String redirectUrl = uriBuilder.build().toUriString();
            
            org.slf4j.LoggerFactory.getLogger(OAuth2SuccessHandler.class)
                .info("Redirecting to callback page: {}", redirectUrl.replaceAll("token=[^&]+", "token=***"));
            
            getRedirectStrategy().sendRedirect(request, response, redirectUrl);
        } catch (Exception e) {
            // Log the error for debugging
            org.slf4j.LoggerFactory.getLogger(OAuth2SuccessHandler.class)
                .error("OAuth2 authentication failed", e);
            
            // On error, redirect to login with error message
            String errorMessage = "OAuth authentication failed. Please try again.";
            if (e.getMessage() != null) {
                errorMessage = e.getMessage();
            }
            
            String errorUrl = UriComponentsBuilder.fromUriString(frontendUrl + "/login")
                    .queryParam("error", "oauth_error")
                    .queryParam("message", URLEncoder.encode(errorMessage, StandardCharsets.UTF_8))
                    .build()
                    .toUriString();
            getRedirectStrategy().sendRedirect(request, response, errorUrl);
        }
    }
    
    private String getProviderId(String provider, OAuth2User oauth2User) {
        java.util.Map<String, Object> attributes = oauth2User.getAttributes();
        
        if ("GOOGLE".equalsIgnoreCase(provider)) {
            return (String) attributes.get("sub");
        } else if ("GITHUB".equalsIgnoreCase(provider)) {
            return String.valueOf(attributes.get("id"));
        }
        
        return String.valueOf(attributes.get("id"));
    }
    
    private String getEmail(String provider, OAuth2User oauth2User) {
        java.util.Map<String, Object> attributes = oauth2User.getAttributes();
        
        if ("GOOGLE".equalsIgnoreCase(provider)) {
            return (String) attributes.get("email");
        } else if ("GITHUB".equalsIgnoreCase(provider)) {
            return (String) attributes.get("email");
        }
        
        return (String) attributes.get("email");
    }
}

