package com.offket.auditservice.consumer;

import com.offket.auditservice.dto.LoginEventRequest;
import com.offket.auditservice.model.LoginStatus;
import com.offket.auditservice.service.LoginEventService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class LoginEventConsumer {

    private final LoginEventService loginEventService;

    @KafkaListener(topics = "${kafka.topics.login-event}", groupId = "audit-service-group")
    public void consumeLoginEvent(Map<String, Object> event) {
        try {
            log.debug("Received login event: {}", event);
            
            LoginEventRequest request = LoginEventRequest.builder()
                    .userId(event.get("userId") != null ? Long.valueOf(event.get("userId").toString()) : null)
                    .username((String) event.get("username"))
                    .userEmail((String) event.get("userEmail"))
                    .status(event.get("status") != null ? LoginStatus.valueOf((String) event.get("status")) : null)
                    .ipAddress((String) event.get("ipAddress"))
                    .userAgent((String) event.get("userAgent"))
                    .deviceInfo((Map<String, Object>) event.get("deviceInfo"))
                    .location((String) event.get("location"))
                    .failureReason((String) event.get("failureReason"))
                    .sessionId((String) event.get("sessionId"))
                    .organizationId(event.get("organizationId") != null ? Long.valueOf(event.get("organizationId").toString()) : null)
                    .isSuspicious(event.get("isSuspicious") != null ? Boolean.valueOf(event.get("isSuspicious").toString()) : false)
                    .suspiciousReason((String) event.get("suspiciousReason"))
                    .build();

            loginEventService.logLoginEvent(request);
        } catch (Exception e) {
            log.error("Error processing login event", e);
        }
    }
}

