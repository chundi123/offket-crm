package com.offket.crm.util;

import com.offket.crm.config.LoggingConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.util.Map;

/**
 * ENTERPRISE-GRADE: Structured Logger
 * 
 * Provides structured logging with:
 * - Correlation IDs
 * - PII masking
 * - Consistent log format
 * - Actionable log messages
 */
public class StructuredLogger {
    
    private final Logger logger;
    
    private StructuredLogger(Class<?> clazz) {
        this.logger = LoggerFactory.getLogger(clazz);
    }
    
    public static StructuredLogger getLogger(Class<?> clazz) {
        return new StructuredLogger(clazz);
    }
    
    /**
     * Log info with correlation ID and context
     */
    public void info(String message, Map<String, Object> context) {
        String correlationId = MDC.get("correlationId");
        String maskedMessage = LoggingConfig.PIIMasker.maskPII(message);
        
        if (context != null && !context.isEmpty()) {
            logger.info("[{}] {} | Context: {}", correlationId, maskedMessage, context);
        } else {
            logger.info("[{}] {}", correlationId, maskedMessage);
        }
    }
    
    /**
     * Log error with correlation ID, context, and exception
     */
    public void error(String message, Map<String, Object> context, Throwable ex) {
        String correlationId = MDC.get("correlationId");
        String maskedMessage = LoggingConfig.PIIMasker.maskPII(message);
        
        if (context != null && !context.isEmpty()) {
            logger.error("[{}] {} | Context: {}", correlationId, maskedMessage, context, ex);
        } else {
            logger.error("[{}] {}", correlationId, maskedMessage, ex);
        }
    }
    
    /**
     * Log warning with correlation ID and context
     */
    public void warn(String message, Map<String, Object> context) {
        String correlationId = MDC.get("correlationId");
        String maskedMessage = LoggingConfig.PIIMasker.maskPII(message);
        
        if (context != null && !context.isEmpty()) {
            logger.warn("[{}] {} | Context: {}", correlationId, maskedMessage, context);
        } else {
            logger.warn("[{}] {}", correlationId, maskedMessage);
        }
    }
    
    /**
     * Log audit event (for compliance)
     */
    public void audit(String action, String userId, String entityType, Long entityId, Map<String, Object> details) {
        String correlationId = MDC.get("correlationId");
        logger.info("[{}] AUDIT | Action: {} | User: {} | Entity: {}:{} | Details: {}", 
                   correlationId, action, userId, entityType, entityId, details);
    }
}

