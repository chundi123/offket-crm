package com.offket.crm.filter;

import com.offket.crm.model.User;
import com.offket.crm.service.AuditLogService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class AuthenticationAuditFilter extends OncePerRequestFilter {

    @Autowired
    @Lazy
    private AuditLogService auditLogService;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain)
            throws ServletException, IOException {
        
        String requestURI = request.getRequestURI();
        
        // Capture login attempts
        if ("/api/auth/login".equals(requestURI) && "POST".equalsIgnoreCase(request.getMethod())) {
            // Log login attempt
            logAuthenticationEvent(request, "LOGIN_ATTEMPT");
        }
        
        // Capture logout attempts
        if ("/api/auth/logout".equals(requestURI) && "POST".equalsIgnoreCase(request.getMethod())) {
            // Log logout attempt
            logAuthenticationEvent(request, "LOGOUT_ATTEMPT");
        }
        
        filterChain.doFilter(request, response);
    }
    
    private void logAuthenticationEvent(HttpServletRequest request, String eventType) {
        try {
            // Get user information if available
            Long userId = null;
            String username = "anonymous";
            
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated() && 
                !"anonymousUser".equals(authentication.getPrincipal())) {
                Object principal = authentication.getPrincipal();
                if (principal instanceof User) {
                    User user = (User) principal;
                    userId = user.getId();
                    username = user.getUsername();
                } else if (principal instanceof String) {
                    username = (String) principal;
                }
            }
            
            // Get IP address
            String ipAddress = getClientIpAddress(request);
            
            // Get user agent
            String userAgent = request.getHeader("User-Agent");
            
            // Get session ID
            String sessionId = request.getSession(false) != null ? request.getSession().getId() : null;
            
            // Log the authentication event
            switch (eventType) {
                case "LOGIN_ATTEMPT":
                    auditLogService.logUserAction(
                            userId,
                            username,
                            "LOGIN_ATTEMPT",
                            "AUTHENTICATION",
                            null,
                            null,
                            "Login attempt",
                            ipAddress,
                            userAgent,
                            sessionId
                    );
                    break;
                    
                case "LOGOUT_ATTEMPT":
                    auditLogService.logUserAction(
                            userId,
                            username,
                            "LOGOUT_ATTEMPT",
                            "AUTHENTICATION",
                            null,
                            "User logged in",
                            null,
                            ipAddress,
                            userAgent,
                            sessionId
                    );
                    break;
            }
        } catch (Exception e) {
            // Don't let logging failures break the authentication process
            e.printStackTrace();
        }
    }
    
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
}