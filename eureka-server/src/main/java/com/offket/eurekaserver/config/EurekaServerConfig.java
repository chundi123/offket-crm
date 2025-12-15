package com.offket.eurekaserver.config;

import org.springframework.cloud.netflix.eureka.server.EurekaServerConfigBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EurekaServerConfig {

    /**
     * Custom Eureka Server Configuration
     * This allows fine-tuning of Eureka server behavior
     */
    @Bean
    public EurekaServerConfigBean eurekaServerConfig() {
        EurekaServerConfigBean config = new EurekaServerConfigBean();
        
        // Enable self-preservation mode
        config.setEnableSelfPreservation(true);
        
        // Eviction interval (how often to check for expired instances)
        config.setEvictionIntervalTimerInMs(60000);
        
        // Renewal threshold update interval
        config.setRenewalThresholdUpdateIntervalMs(900000);
        
        // Renewal percent threshold (85% of instances must be renewing)
        config.setRenewalPercentThreshold(0.85);
        
        // Response cache settings
        config.setResponseCacheUpdateIntervalMs(30000);
        config.setResponseCacheAutoExpirationInSeconds(180);
        
        // Peer node settings
        config.setPeerNodeReadTimeoutMs(200);
        config.setPeerNodeTotalConnections(1000);
        config.setPeerNodeTotalConnectionsPerHost(500);
        config.setPeerNodeConnectionIdleTimeoutSeconds(30);
        
        return config;
    }
}

