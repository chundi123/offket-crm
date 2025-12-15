package com.offket.crm.config;

import ch.qos.logback.classic.PatternLayout;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.pattern.PatternLayoutEncoderBase;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * ENTERPRISE-GRADE: Logging Configuration
 * 
 * Features:
 * - Correlation IDs for request tracing
 * - PII masking in logs
 * - Structured logging
 * - Low noise (removed debug logs from production paths)
 */
@Configuration
public class LoggingConfig {

    /**
     * ENTERPRISE-GRADE: Correlation ID Filter
     * 
     * Adds unique correlation ID to each request for tracing
     * Correlation ID is available in MDC for all logs in the request lifecycle
     */
    @Bean
    public CorrelationIdFilter correlationIdFilter() {
        return new CorrelationIdFilter();
    }

    public static class CorrelationIdFilter extends OncePerRequestFilter {
        @Override
        protected void doFilterInternal(HttpServletRequest request, 
                                       HttpServletResponse response, 
                                       FilterChain filterChain)
                throws ServletException, IOException {
            try {
                // Generate or use existing correlation ID
                String correlationId = request.getHeader("X-Correlation-ID");
                if (correlationId == null || correlationId.isEmpty()) {
                    correlationId = UUID.randomUUID().toString();
                }
                
                // Add to MDC for logging
                MDC.put("correlationId", correlationId);
                
                // Add to response header
                response.setHeader("X-Correlation-ID", correlationId);
                
                filterChain.doFilter(request, response);
            } finally {
                // Clean up MDC after request
                MDC.clear();
            }
        }
    }

    /**
     * ENTERPRISE-GRADE: PII Masking Utility
     * 
     * Masks sensitive information in logs:
     * - Email addresses
     * - Phone numbers
     * - Credit card numbers
     * - SSN
     */
    public static class PIIMasker {
        private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Z|a-z]{2,}\\b"
        );
        private static final Pattern PHONE_PATTERN = Pattern.compile(
            "\\b(\\+?\\d{1,3}[-.]?)?\\(?\\d{3}\\)?[-.]?\\d{3}[-.]?\\d{4}\\b"
        );
        private static final Pattern CREDIT_CARD_PATTERN = Pattern.compile(
            "\\b\\d{4}[\\s-]?\\d{4}[\\s-]?\\d{4}[\\s-]?\\d{4}\\b"
        );
        private static final Pattern SSN_PATTERN = Pattern.compile(
            "\\b\\d{3}-\\d{2}-\\d{4}\\b"
        );

        /**
         * Mask PII in log messages
         * 
         * @param message Original log message
         * @return Masked message with PII replaced
         */
        public static String maskPII(String message) {
            if (message == null) {
                return null;
            }
            
            String masked = message;
            
            // Mask email addresses
            masked = EMAIL_PATTERN.matcher(masked).replaceAll(match -> {
                String email = match.group();
                int atIndex = email.indexOf('@');
                if (atIndex > 0) {
                    return email.substring(0, Math.min(2, atIndex)) + "***@" + email.substring(atIndex + 1);
                }
                return "***@***";
            });
            
            // Mask phone numbers
            masked = PHONE_PATTERN.matcher(masked).replaceAll("***-***-****");
            
            // Mask credit card numbers
            masked = CREDIT_CARD_PATTERN.matcher(masked).replaceAll("****-****-****-****");
            
            // Mask SSN
            masked = SSN_PATTERN.matcher(masked).replaceAll("***-**-****");
            
            return masked;
        }
    }
}

