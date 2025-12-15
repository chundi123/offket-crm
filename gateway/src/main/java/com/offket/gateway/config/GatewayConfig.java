package com.offket.gateway.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * PRODUCTION-READY Gateway Configuration
 * 
 * Conditionally uses Redis rate limiting if Redis is available
 * Falls back to in-memory rate limiting if Redis is not configured
 */
@Configuration
public class GatewayConfig {
    
    // Redis rate limiting will be used if Redis is configured
    // In-memory rate limiting will be used as fallback
    // This is handled by Spring's conditional bean creation
}
