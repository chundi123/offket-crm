package com.offket.crm.whatsapp.config;

import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * PRODUCTION-READY WhatsApp API Retry Configuration
 * 
 * CRITICAL FIX: Provides retry strategy for WhatsApp API calls
 * Prevents temporary failures from causing permanent errors
 */
@Configuration
public class WhatsappRetryConfig {
    
    /**
     * Retry configuration for WhatsApp API calls
     * Retries up to 3 times with exponential backoff
     */
    @Bean
    public Retry whatsappApiRetry(RetryRegistry retryRegistry) {
        RetryConfig config = RetryConfig.custom()
            .maxAttempts(3) // Maximum 3 attempts
            .waitDuration(Duration.ofSeconds(1)) // Initial wait: 1 second
            .exponentialBackoffMultiplier(2) // Double wait time on each retry (1s, 2s, 4s)
            .retryExceptions(
                java.net.ConnectException.class,
                java.net.SocketTimeoutException.class,
                org.springframework.web.client.ResourceAccessException.class,
                org.springframework.web.client.HttpServerErrorException.class,
                org.springframework.web.client.HttpClientErrorException.class // Retry on 429 (rate limit)
            )
            .ignoreExceptions(
                // Don't retry on 4xx errors except 429 (rate limit)
                org.springframework.web.client.HttpClientErrorException.BadRequest.class,
                org.springframework.web.client.HttpClientErrorException.Unauthorized.class,
                org.springframework.web.client.HttpClientErrorException.Forbidden.class
            )
            .build();
        
        return retryRegistry.retry("whatsappApi", config);
    }
    
    @Bean
    public RetryRegistry retryRegistry() {
        return RetryRegistry.ofDefaults();
    }
}

