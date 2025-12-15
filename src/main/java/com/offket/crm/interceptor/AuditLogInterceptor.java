package com.offket.crm.interceptor;

import com.offket.crm.model.User;
import com.offket.crm.service.AuditLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuditLogInterceptor implements HandlerInterceptor {

    @Autowired
    private AuditLogService auditLogService;

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) throws Exception {
        // Log the request
        String method = request.getMethod();
        String uri = request.getRequestURI();
        String action = getActionFromMethod(method);
        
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
        HttpSession session = request.getSession(false);
        String sessionId = session != null ? session.getId() : null;
        
        // Log significant actions
        if (shouldLogAction(method, uri)) {
            auditLogService.logUserAction(
                    userId,
                    username,
                    action,
                    "REQUEST",
                    null,
                    null,
                    method + " " + uri,
                    ipAddress,
                    userAgent,
                    sessionId
            );
        }
        
        return true;
    }
    
    private String getActionFromMethod(String method) {
        switch (method.toUpperCase()) {
            case "GET": return "READ";
            case "POST": return "CREATE";
            case "PUT": return "UPDATE";
            case "DELETE": return "DELETE";
            default: return "ACCESS";
        }
    }
    
    private boolean shouldLogAction(String method, String uri) {
        // Log significant actions (not static resources)
        return !uri.startsWith("/css") && 
               !uri.startsWith("/js") && 
               !uri.startsWith("/images") && 
               !uri.startsWith("/favicon") &&
               !uri.startsWith("/webjars") &&
               !uri.startsWith("/v3/api-docs") &&
               !uri.startsWith("/swagger-ui");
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