package com.offket.crm.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.crm.model.User;
import com.offket.crm.service.AuditLogService;
import com.offket.crm.service.SecurityService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.HashMap;
import java.util.Map;

/**
 * Helper utility for automatic audit logging with HTTP request context
 */
public class AuditLogHelper {
    
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * Log entity creation with automatic context detection
     */
    public static void logCreate(String entityType, Long entityId, Object entity, 
                                AuditLogService auditLogService, SecurityService securityService) {
        try {
            User currentUser = securityService.getCurrentUser();
            String username = currentUser != null ? currentUser.getUsername() : "system";
            Long userId = currentUser != null ? currentUser.getId() : null;
            
            String newValue = serializeEntity(entity);
            RequestContext context = getRequestContext();
            
            auditLogService.logUserAction(
                userId,
                username,
                "CREATE",
                entityType,
                entityId,
                null,
                newValue,
                context.ipAddress,
                context.userAgent,
                context.sessionId
            );
        } catch (Exception e) {
            // Don't let audit logging break the application
            org.slf4j.LoggerFactory.getLogger(AuditLogHelper.class)
                .warn("Failed to log CREATE audit: {}", e.getMessage());
        }
    }
    
    /**
     * Log entity update with field-level change tracking
     */
    public static void logUpdate(String entityType, Long entityId, Object oldEntity, Object newEntity,
                                AuditLogService auditLogService, SecurityService securityService) {
        try {
            User currentUser = securityService.getCurrentUser();
            String username = currentUser != null ? currentUser.getUsername() : "system";
            Long userId = currentUser != null ? currentUser.getId() : null;
            
            String oldValue = serializeEntity(oldEntity);
            String newValue = serializeEntity(newEntity);
            
            // Track field-level changes
            String changes = trackFieldChanges(oldEntity, newEntity);
            
            RequestContext context = getRequestContext();
            
            auditLogService.logUserAction(
                userId,
                username,
                "UPDATE",
                entityType,
                entityId,
                oldValue,
                newValue + (changes != null ? " | Changes: " + changes : ""),
                context.ipAddress,
                context.userAgent,
                context.sessionId
            );
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(AuditLogHelper.class)
                .warn("Failed to log UPDATE audit: {}", e.getMessage());
        }
    }
    
    /**
     * Log entity deletion
     */
    public static void logDelete(String entityType, Long entityId, Object entity,
                                AuditLogService auditLogService, SecurityService securityService) {
        try {
            User currentUser = securityService.getCurrentUser();
            String username = currentUser != null ? currentUser.getUsername() : "system";
            Long userId = currentUser != null ? currentUser.getId() : null;
            
            String oldValue = serializeEntity(entity);
            RequestContext context = getRequestContext();
            
            auditLogService.logUserAction(
                userId,
                username,
                "DELETE",
                entityType,
                entityId,
                oldValue,
                null,
                context.ipAddress,
                context.userAgent,
                context.sessionId
            );
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(AuditLogHelper.class)
                .warn("Failed to log DELETE audit: {}", e.getMessage());
        }
    }
    
    /**
     * Track field-level changes between old and new entity
     */
    private static String trackFieldChanges(Object oldEntity, Object newEntity) {
        if (oldEntity == null || newEntity == null) {
            return null;
        }
        
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> oldMap = (Map<String, Object>) objectMapper.convertValue(oldEntity, Map.class);
            @SuppressWarnings("unchecked")
            Map<String, Object> newMap = (Map<String, Object>) objectMapper.convertValue(newEntity, Map.class);
            
            Map<String, String> changes = new HashMap<>();
            for (String key : newMap.keySet()) {
                Object oldVal = oldMap.get(key);
                Object newVal = newMap.get(key);
                
                // Skip certain fields
                if (key.equals("updatedAt") || key.equals("createdAt") || key.equals("id")) {
                    continue;
                }
                
                if (oldVal == null && newVal != null) {
                    changes.put(key, "null -> " + newVal);
                } else if (oldVal != null && newVal == null) {
                    changes.put(key, oldVal + " -> null");
                } else if (oldVal != null && newVal != null && !oldVal.equals(newVal)) {
                    changes.put(key, oldVal + " -> " + newVal);
                }
            }
            
            if (changes.isEmpty()) {
                return null;
            }
            
            return changes.toString();
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * Serialize entity to JSON string
     */
    private static String serializeEntity(Object entity) {
        if (entity == null) {
            return null;
        }
        
        try {
            return objectMapper.writeValueAsString(entity);
        } catch (Exception e) {
            // Fallback to toString if serialization fails
            try {
                if (entity instanceof com.offket.crm.model.BaseEntity) {
                    Long id = ((com.offket.crm.model.BaseEntity) entity).getId();
                    return "{\"id\":" + id + ",\"class\":\"" + entity.getClass().getSimpleName() + "\"}";
                }
                return entity.toString();
            } catch (Exception ex) {
                return "{\"error\":\"serialization_failed\"}";
            }
        }
    }
    
    /**
     * Get HTTP request context (IP, user agent, session)
     */
    private static RequestContext getRequestContext() {
        RequestContext context = new RequestContext();
        
        try {
            ServletRequestAttributes attributes = 
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                context.ipAddress = getClientIpAddress(request);
                context.userAgent = request.getHeader("User-Agent");
                context.sessionId = request.getSession(false) != null ? 
                    request.getSession().getId() : null;
            }
        } catch (Exception e) {
            // Ignore - context is optional
        }
        
        return context;
    }
    
    /**
     * Extract client IP address from request
     */
    private static String getClientIpAddress(HttpServletRequest request) {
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
    
    /**
     * Inner class to hold request context
     */
    private static class RequestContext {
        String ipAddress;
        String userAgent;
        String sessionId;
    }
}

