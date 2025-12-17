package com.offket.crm.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Handles OAuth2 authentication failures
 */
@Component
public class OAuth2FailureHandler extends SimpleUrlAuthenticationFailureHandler {

    // CRITICAL FIX: Use environment variable instead of hardcoded URL
    // In production, set FRONTEND_URL environment variable
    @org.springframework.beans.factory.annotation.Value("${frontend.url:http://localhost:3000}")
    private String frontendUrl;

    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                       HttpServletResponse response,
                                       AuthenticationException exception) throws IOException, ServletException {
        
        // Log the error for debugging
        String errorMessage = exception.getMessage() != null ? exception.getMessage() : "OAuth authentication failed";
        org.slf4j.LoggerFactory.getLogger(OAuth2FailureHandler.class)
            .error("OAuth2 authentication failed: {}", errorMessage, exception);
        
        // Check if it's a token exchange error (401) - likely wrong client secret
        if (errorMessage.contains("invalid_token_response") || errorMessage.contains("401")) {
            errorMessage = "OAuth configuration error: Please verify your Google Client ID and Client Secret are correct. The Client Secret might be wrong.";
            org.slf4j.LoggerFactory.getLogger(OAuth2FailureHandler.class)
                .error("OAuth token exchange failed - likely incorrect Client Secret. Check GOOGLE_CLIENT_SECRET environment variable.");
        }
        
        // Redirect to login page with error message
        String errorUrl = java.net.URI.create(frontendUrl + "/login")
                .resolve("?error=oauth_error&message=" + 
                    URLEncoder.encode(errorMessage, StandardCharsets.UTF_8))
                .toString();
        
        org.slf4j.LoggerFactory.getLogger(OAuth2FailureHandler.class)
            .info("Redirecting to login page with error: {}", errorUrl);
        
        getRedirectStrategy().sendRedirect(request, response, errorUrl);
    }
}

