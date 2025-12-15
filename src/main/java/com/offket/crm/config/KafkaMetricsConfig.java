package com.offket.crm.config;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;

/**
 * ENTERPRISE-GRADE: Kafka Metrics Configuration
 * 
 * CRITICAL: Exposes Kafka consumer lag and other metrics for monitoring
 * 
 * Metrics Exposed:
 * - Consumer lag (critical for detecting processing delays)
 * - Consumer records consumed
 * - Consumer records rate
 * - Consumer fetch rate
 * 
 * These metrics are available at:
 * - /actuator/metrics/kafka.consumer.records.lag.max
 * - /actuator/metrics/kafka.consumer.records.lag
 * - /actuator/prometheus
 * 
 * Note: Kafka metrics are automatically collected by Spring Boot Actuator
 * when Kafka is configured. No additional bean configuration needed.
 * Spring Boot Actuator automatically registers Kafka metrics with Micrometer.
 */
@Configuration
@ConditionalOnProperty(name = "spring.kafka.bootstrap-servers")
public class KafkaMetricsConfig {
    
    // Kafka metrics are automatically collected by Spring Boot Actuator
    // when Kafka is on the classpath. No manual configuration needed.
    // Metrics are exposed via /actuator/metrics/kafka.* endpoints.
}

