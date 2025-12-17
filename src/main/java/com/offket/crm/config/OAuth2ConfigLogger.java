package com.offket.crm.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Logs OAuth2 configuration values for debugging
 * This helps verify what Spring Boot is actually using
 */
@Component
public class OAuth2ConfigLogger {
    
    private static final Logger logger = LoggerFactory.getLogger(OAuth2ConfigLogger.class);
    
    @Value("${spring.security.oauth2.client.registration.google.client-id:}")
    private String googleClientId;
    
    @Value("${spring.security.oauth2.client.registration.google.client-secret:}")
    private String googleClientSecret;
    
    @Value("${spring.security.oauth2.client.registration.github.client-id:}")
    private String githubClientId;
    
    @Value("${spring.security.oauth2.client.registration.github.client-secret:}")
    private String githubClientSecret;
    
    @PostConstruct
    public void logOAuthConfig() {
        logger.info("=== OAuth2 Configuration Values (for debugging) ===");
        
        // Google OAuth
        if (googleClientId != null && !googleClientId.isEmpty() && 
            !googleClientId.equals("your-google-client-id")) {
            logger.info("Google Client ID: {} (length: {})", 
                googleClientId.substring(0, Math.min(30, googleClientId.length())) + "...",
                googleClientId.length());
        } else {
            logger.warn("Google Client ID: NOT CONFIGURED");
        }
        
        if (googleClientSecret != null && !googleClientSecret.isEmpty() && 
            !googleClientSecret.equals("your-google-client-secret")) {
            int secretLength = googleClientSecret.length();
            String preview = secretLength > 10 
                ? googleClientSecret.substring(0, 7) + "..." + googleClientSecret.substring(secretLength - 3)
                : "***";
            logger.info("Google Client Secret: {} (length: {})", preview, secretLength);
        } else {
            logger.warn("Google Client Secret: NOT CONFIGURED");
        }
        
        // GitHub OAuth
        if (githubClientId != null && !githubClientId.isEmpty() && 
            !githubClientId.equals("your-github-client-id")) {
            logger.info("GitHub Client ID: {} (length: {})", 
                githubClientId.substring(0, Math.min(20, githubClientId.length())) + "...",
                githubClientId.length());
        } else {
            logger.warn("GitHub Client ID: NOT CONFIGURED");
        }
        
        if (githubClientSecret != null && !githubClientSecret.isEmpty() && 
            !githubClientSecret.equals("your-github-client-secret")) {
            int secretLength = githubClientSecret.length();
            String preview = secretLength > 10 
                ? githubClientSecret.substring(0, 7) + "..." + githubClientSecret.substring(secretLength - 3)
                : "***";
            logger.info("GitHub Client Secret: {} (length: {})", preview, secretLength);
        } else {
            logger.warn("GitHub Client Secret: NOT CONFIGURED");
        }
        
        logger.info("==================================================");
    }
}

