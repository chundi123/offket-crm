package com.offket.crm.config;

import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;
import io.github.resilience4j.core.IntervalFunction;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * PRODUCTION-READY External API Retry Configuration
 * 
 * CRITICAL FIX: Provides retry strategy for external API calls (WhatsApp, Email, SMS)
 * Prevents temporary failures from causing permanent errors
 * 
 * Features:
 * - Exponential backoff
 * - Max retry attempts
 * - Configurable wait duration
 * - Retry on specific exceptions
 */
@Configuration
public class ExternalApiRetryConfig {
    
    /**
     * Retry configuration for WhatsApp API calls
     * Retries up to 3 times with exponential backoff
     */
    @Bean
    public Retry whatsappApiRetry(RetryRegistry retryRegistry) {
        RetryConfig config = RetryConfig.custom()
            .maxAttempts(3) // Maximum 3 attempts
            .intervalFunction(IntervalFunction.ofExponentialBackoff(
                Duration.ofSeconds(1), // Initial wait: 1 second
                2.0 // Multiplier: double wait time on each retry (1s, 2s, 4s)
            ))
            .retryExceptions(
                java.net.ConnectException.class,
                java.net.SocketTimeoutException.class,
                org.springframework.web.client.ResourceAccessException.class,
                org.springframework.web.client.HttpServerErrorException.class
            )
            .ignoreExceptions(
                org.springframework.web.client.HttpClientErrorException.class // Don't retry 4xx errors
            )
            .build();
        
        return retryRegistry.retry("whatsappApi", config);
    }
    
    /**
     * Retry configuration for Email API calls
     * Retries up to 3 times with exponential backoff
     */
    @Bean
    public Retry emailApiRetry(RetryRegistry retryRegistry) {
        RetryConfig config = RetryConfig.custom()
            .maxAttempts(3)
            .intervalFunction(IntervalFunction.ofExponentialBackoff(
                Duration.ofSeconds(1), // Initial wait: 1 second
                2.0 // Multiplier: double wait time on each retry
            ))
            .retryExceptions(
                jakarta.mail.MessagingException.class,
                java.net.ConnectException.class,
                java.net.SocketTimeoutException.class
            )
            .build();
        
        return retryRegistry.retry("emailApi", config);
    }
    
    /**
     * Retry configuration for SMS API calls
     * Retries up to 3 times with exponential backoff
     */
    @Bean
    public Retry smsApiRetry(RetryRegistry retryRegistry) {
        RetryConfig config = RetryConfig.custom()
            .maxAttempts(3)
            .intervalFunction(IntervalFunction.ofExponentialBackoff(
                Duration.ofSeconds(1), // Initial wait: 1 second
                2.0 // Multiplier: double wait time on each retry
            ))
            .retryExceptions(
                java.net.ConnectException.class,
                java.net.SocketTimeoutException.class,
                org.springframework.web.client.ResourceAccessException.class
            )
            .build();
        
        return retryRegistry.retry("smsApi", config);
    }
    
    @Bean
    public RetryRegistry retryRegistry() {
        return RetryRegistry.ofDefaults();
    }
}

