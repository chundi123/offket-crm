package com.offket.crm.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.crm.model.User;
import com.offket.crm.service.AuditLogService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class AuditAspect {

    @Autowired
    private AuditLogService auditLogService;
    
    @Autowired
    private ObjectMapper objectMapper;

    @Around("execution(* com.offket.crm.service.*Service+.create*(..)) || " +
            "execution(* com.offket.crm.service.*Service+.update*(..)) || " +
            "execution(* com.offket.crm.service.*Service+.delete*(..))")
    public Object logEntityChanges(ProceedingJoinPoint joinPoint) throws Throwable {
        // Get method name to determine action type
        String methodName = joinPoint.getSignature().getName();
        String action = getActionFromMethodName(methodName);
        
        // Get entity type from the first parameter
        Object[] args = joinPoint.getArgs();
        String entityType = "UNKNOWN";
        Long entityId = null;
        
        if (args.length > 0 && args[0] != null) {
            Object entity = args[0];
            entityType = entity.getClass().getSimpleName().toUpperCase();
            
            // Try to get entity ID if it's an entity object
            try {
                java.lang.reflect.Method getIdMethod = entity.getClass().getMethod("getId");
                Object id = getIdMethod.invoke(entity);
                if (id instanceof Long) {
                    entityId = (Long) id;
                }
            } catch (Exception e) {
                // Ignore if we can't get the ID
            }
        }
        
        // Get user information
        Long userId = null;
        String username = "system";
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
        
        // For update operations, try to get the old value before proceeding
        String oldValue = null;
        if ("UPDATE".equals(action) && entityId != null) {
            try {
                // Try to get existing entity from database before update
                oldValue = getExistingEntityValue(entityType, entityId);
            } catch (Exception e) {
                // Ignore exceptions
            }
        }
        
        // Proceed with the method execution
        Object result = joinPoint.proceed();
        
        // Log the action
        try {
            String newValue = action.equals("DELETE") ? null : serializeObject(result);
            
            // If we didn't get oldValue earlier, try again for CREATE operations
            if (oldValue == null && action.equals("CREATE")) {
                oldValue = null; // CREATE operations don't have old values
            } else if (oldValue == null) {
                // For UPDATE operations, if we still don't have oldValue, use the argument
                oldValue = serializeObject(args.length > 0 ? args[0] : null);
            }
            
            auditLogService.logUserAction(
                    userId,
                    username,
                    action,
                    entityType,
                    entityId,
                    oldValue,
                    newValue,
                    null,
                    null,
                    null
            );
        } catch (Exception e) {
            // Don't let logging failures break the application
            // Log error but don't print stack trace for lazy loading exceptions
            if (e instanceof org.hibernate.LazyInitializationException) {
                org.slf4j.LoggerFactory.getLogger(AuditAspect.class)
                    .warn("LazyInitializationException in audit logging for {}: {}", entityType, e.getMessage());
            } else {
                org.slf4j.LoggerFactory.getLogger(AuditAspect.class)
                    .error("Error in audit logging for {}: {}", entityType, e.getMessage(), e);
            }
        }
        
        return result;
    }
    
    private String getExistingEntityValue(String entityType, Long entityId) {
        try {
            switch (entityType) {
                case "USER":
                    // Handle user entity
                    break;
                case "LEAD":
                    // Handle lead entity
                    break;
                case "DEAL":
                    // Handle deal entity
                    break;
                case "CONTACT":
                    // Handle contact entity
                    break;
                case "TASK":
                    // Handle task entity
                    break;
                case "TICKET":
                    // Handle ticket entity
                    break;
                default:
                    return null;
            }
        } catch (Exception e) {
            // Ignore exceptions
        }
        return null;
    }

    private String getActionFromMethodName(String methodName) {
        if (methodName.startsWith("create") || methodName.startsWith("save")) {
            return "CREATE";
        } else if (methodName.startsWith("update")) {
            return "UPDATE";
        } else if (methodName.startsWith("delete")) {
            return "DELETE";
        } else {
            return "MODIFY";
        }
    }
    
    private String serializeObject(Object obj) {
        if (obj == null) {
            return null;
        }
        
        try {
            // Try to serialize with ObjectMapper first
            return objectMapper.writeValueAsString(obj);
        } catch (org.hibernate.LazyInitializationException e) {
            // Handle lazy loading exception - return a safe representation
            try {
                // Try to get just the ID and class name
                if (obj instanceof com.offket.crm.model.BaseEntity) {
                    Long id = ((com.offket.crm.model.BaseEntity) obj).getId();
                    return "{\"id\":" + id + ",\"class\":\"" + obj.getClass().getSimpleName() + "\"}";
                }
                return "{\"class\":\"" + obj.getClass().getSimpleName() + "\"}";
            } catch (Exception ex) {
                return "{\"error\":\"serialization_failed\"}";
            }
        } catch (Exception e) {
            // For other exceptions, try toString() but catch lazy loading issues
            try {
                return obj.toString();
            } catch (org.hibernate.LazyInitializationException lazyEx) {
                // If toString() also fails due to lazy loading, return safe representation
                try {
                    if (obj instanceof com.offket.crm.model.BaseEntity) {
                        Long id = ((com.offket.crm.model.BaseEntity) obj).getId();
                        return "{\"id\":" + id + ",\"class\":\"" + obj.getClass().getSimpleName() + "\"}";
                    }
                    return "{\"class\":\"" + obj.getClass().getSimpleName() + "\"}";
                } catch (Exception ex) {
                    return "{\"error\":\"serialization_failed\"}";
                }
            } catch (Exception ex) {
                return "{\"error\":\"serialization_failed\",\"message\":\"" + ex.getMessage() + "\"}";
            }
        }
    }
}