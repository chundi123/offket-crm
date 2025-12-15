package com.offket.crm.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import com.offket.crm.event.NotificationEvent;
import com.offket.crm.service.KafkaNotificationService;
import com.offket.crm.service.WebSocketNotificationService;
import com.fasterxml.jackson.databind.ObjectMapper;

@Configuration
@Profile("test")
public class TestMailConfig {

    @Bean
    @Primary
    public JavaMailSender javaMailSender() {
        // Provide a lightweight mail sender for tests; no real SMTP connection.
        return new JavaMailSenderImpl();
    }

    @Bean
    @Primary
    public KafkaNotificationService kafkaNotificationService() {
        // No-op Kafka service for tests
        // Note: The real KafkaNotificationService is marked with @Profile("!test"),
        // so this bean is only created when tests need a KafkaNotificationService bean.
        // We create a test implementation that doesn't require KafkaTemplate
        return new TestKafkaNotificationService();
    }
    
    // Test implementation that doesn't require Kafka
    private static class TestKafkaNotificationService extends KafkaNotificationService {
        public TestKafkaNotificationService() {
            // Pass null for kafkaTemplate - the sendNotification method will handle it gracefully
            // or we override it to be a no-op
            super(null, new ObjectMapper());
        }
        
        @Override
        public void sendNotification(NotificationEvent notificationEvent) {
            // no-op for tests - don't send to Kafka
        }
    }

    @Bean
    @Primary
    public WebSocketNotificationService webSocketNotificationService() {
        // No-op websocket broadcaster for tests
        return new WebSocketNotificationService() {
            @Override
            public void sendNotificationToUser(Long userId, com.offket.crm.model.Notification notification) {
                // no-op
            }

            @Override
            public void broadcastNotification(com.offket.crm.model.Notification notification) {
                // no-op
            }
        };
    }
}

