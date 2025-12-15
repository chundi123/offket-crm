package com.offket.crm.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * PRODUCTION-READY Async Configuration
 * 
 * CRITICAL: Provides thread pool for async operations (email, WhatsApp, etc.)
 * Prevents blocking of request threads and Kafka consumers
 * 
 * Configuration:
 * - Core pool size: 5 threads (minimum)
 * - Max pool size: 20 threads (scales up under load)
 * - Queue capacity: 100 tasks (buffers during spikes)
 * - Thread name prefix: "async-" for easy monitoring
 */
@Configuration
@EnableAsync
public class AsyncConfig {

    /**
     * Thread pool executor for async email/WhatsApp operations
     * 
     * Why this configuration:
     * - Core pool size 5: Handles normal load
     * - Max pool size 20: Scales up during peak load
     * - Queue capacity 100: Prevents rejection during spikes
     * - Keep-alive 60s: Reclaims threads after idle period
     */
    @Bean(name = "asyncExecutor")
    public Executor asyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5); // Minimum threads
        executor.setMaxPoolSize(20); // Maximum threads (scales up under load)
        executor.setQueueCapacity(100); // Buffer for task queue
        executor.setThreadNamePrefix("async-"); // Easy identification in logs
        executor.setKeepAliveSeconds(60); // Reclaim idle threads after 60s
        executor.setWaitForTasksToCompleteOnShutdown(true); // Graceful shutdown
        executor.setAwaitTerminationSeconds(30); // Wait up to 30s for tasks to complete
        executor.initialize();
        return executor;
    }
}

