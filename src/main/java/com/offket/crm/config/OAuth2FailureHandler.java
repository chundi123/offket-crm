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
        
        String errorUrl = java.net.URI.create(frontendUrl + "/login")
                .resolve("?error=oauth_error&message=" + 
                    URLEncoder.encode(exception.getMessage() != null ? exception.getMessage() : "OAuth authentication failed", 
                    StandardCharsets.UTF_8))
                .toString();
        
        getRedirectStrategy().sendRedirect(request, response, errorUrl);
    }
}

