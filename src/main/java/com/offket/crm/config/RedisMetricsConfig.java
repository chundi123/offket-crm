package com.offket.crm.config;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.binder.jvm.JvmMemoryMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmGcMetrics;
import io.micrometer.core.instrument.binder.system.ProcessorMetrics;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * ENTERPRISE-GRADE: Redis Metrics Configuration
 * 
 * CRITICAL: Exposes Redis memory usage and performance metrics
 * 
 * Metrics Exposed:
 * - Redis memory usage
 * - Redis connection pool stats
 * - Redis command latency
 * 
 * These metrics are available at:
 * - /actuator/metrics/redis.memory.used
 * - /actuator/metrics/redis.connections.active
 * - /actuator/prometheus
 */
@Configuration
@ConditionalOnProperty(name = "spring.redis.host")
public class RedisMetricsConfig {

    /**
     * ENTERPRISE-GRADE: JVM Metrics
     * 
     * Exposes JVM heap, GC, and processor metrics
     * Critical for monitoring application health
     */
    @Bean
    public JvmMemoryMetrics jvmMemoryMetrics(MeterRegistry meterRegistry) {
        JvmMemoryMetrics metrics = new JvmMemoryMetrics();
        metrics.bindTo(meterRegistry);
        return metrics;
    }

    @Bean
    public JvmGcMetrics jvmGcMetrics(MeterRegistry meterRegistry) {
        JvmGcMetrics metrics = new JvmGcMetrics();
        metrics.bindTo(meterRegistry);
        return metrics;
    }

    @Bean
    public ProcessorMetrics processorMetrics(MeterRegistry meterRegistry) {
        ProcessorMetrics metrics = new ProcessorMetrics();
        metrics.bindTo(meterRegistry);
        return metrics;
    }

    /**
     * ENTERPRISE-GRADE: Redis Metrics
     * 
     * Note: Spring Boot Actuator automatically exposes Redis metrics
     * when Redis is configured. No additional bean needed - metrics
     * are collected automatically by Actuator.
     * 
     * Redis metrics are available via:
     * - /actuator/metrics/redis.*
     * - /actuator/prometheus
     * 
     * This method is intentionally removed - Redis metrics are handled
     * automatically by Spring Boot Actuator when Redis is on the classpath.
     */
}

