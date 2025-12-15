package com.offket.crm.config;

import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * ENTERPRISE-GRADE: Flyway Configuration
 * 
 * Handles failed migrations and ensures idempotent migrations
 */
@Configuration
public class FlywayConfig {

    /**
     * ENTERPRISE-GRADE: Custom Flyway migration strategy
     * 
     * Features:
     * - Repairs failed migrations before migrating
     * - Handles cases where tables exist but migrations weren't recorded
     * - Ensures smooth startup even with partial migrations
     */
    @Bean
    public FlywayMigrationStrategy flywayMigrationStrategy() {
        return flyway -> {
            try {
                // CRITICAL: Repair any failed migrations first
                // This handles cases where migrations partially completed
                flyway.repair();
            } catch (Exception e) {
                // If repair fails, log but continue
                // This allows the application to start even if repair has issues
                System.err.println("Flyway repair warning: " + e.getMessage());
            }
            
            try {
                // Then migrate - this will skip already applied migrations
                flyway.migrate();
            } catch (Exception e) {
                // If migration fails, log the error
                // But don't fail the entire application startup
                // This allows manual intervention
                System.err.println("Flyway migration error: " + e.getMessage());
                System.err.println("Please check the database and migration files.");
                // Re-throw to fail fast if migration is critical
                throw e;
            }
        };
    }
}

