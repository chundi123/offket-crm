package com.offket.crm.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * Validates OAuth configuration on application startup
 * Warns if OAuth credentials are not properly configured
 */
@Component
public class OAuthConfigValidator {
    
    private static final Logger logger = LoggerFactory.getLogger(OAuthConfigValidator.class);
    
    private final Environment environment;
    
    @Value("${spring.security.oauth2.client.registration.google.client-id:}")
    private String googleClientId;
    
    @Value("${spring.security.oauth2.client.registration.google.client-secret:}")
    private String googleClientSecret;
    
    public OAuthConfigValidator(Environment environment) {
        this.environment = environment;
    }
    
    @PostConstruct
    public void validateOAuthConfig() {
        logger.info("=== Validating OAuth Configuration ===");
        
        // Check Google OAuth
        String envClientId = environment.getProperty("GOOGLE_CLIENT_ID");
        String envClientSecret = environment.getProperty("GOOGLE_CLIENT_SECRET");
        
        if (googleClientId == null || googleClientId.isEmpty() || 
            googleClientId.equals("your-google-client-id") ||
            (envClientId == null || envClientId.isEmpty())) {
            logger.error("⚠️  GOOGLE_CLIENT_ID is not configured!");
            logger.error("   Set environment variable: GOOGLE_CLIENT_ID");
            logger.error("   Or update application.yml with your Google OAuth Client ID");
            logger.error("   Google OAuth login will NOT work until this is fixed!");
        } else {
            logger.info("✅ Google OAuth Client ID is configured: {}", 
                googleClientId.substring(0, Math.min(20, googleClientId.length())) + "...");
        }
        
        if (googleClientSecret == null || googleClientSecret.isEmpty() || 
            googleClientSecret.equals("your-google-client-secret") ||
            (envClientSecret == null || envClientSecret.isEmpty())) {
            logger.error("⚠️  GOOGLE_CLIENT_SECRET is not configured!");
            logger.error("   Set environment variable: GOOGLE_CLIENT_SECRET");
            logger.error("   Or update application.yml with your Google OAuth Client Secret");
            logger.error("   Google OAuth login will NOT work until this is fixed!");
        } else {
            logger.info("✅ Google OAuth Client Secret is configured");
            // Log first and last few characters for verification (without exposing full secret)
            int secretLength = googleClientSecret.length();
            if (secretLength > 10) {
                String preview = googleClientSecret.substring(0, 7) + "..." + 
                               googleClientSecret.substring(secretLength - 3);
                logger.info("   Secret preview: {} (length: {} chars)", preview, secretLength);
            }
        }
        
        logger.info("=======================================");
    }
}

