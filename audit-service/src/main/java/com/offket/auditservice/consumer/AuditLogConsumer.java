package com.offket.auditservice.consumer;

import com.offket.auditservice.dto.AuditLogRequest;
import com.offket.auditservice.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuditLogConsumer {

    private final AuditLogService auditLogService;

    @KafkaListener(topics = "${kafka.topics.audit-log}", groupId = "audit-service-group")
    public void consumeAuditLog(Map<String, Object> event) {
        try {
            log.debug("Received audit log event: {}", event);
            
            AuditLogRequest request = AuditLogRequest.builder()
                    .logType(com.offket.auditservice.model.AuditLogType.valueOf((String) event.get("logType")))
                    .logLevel(event.get("logLevel") != null ? 
                            com.offket.auditservice.model.AuditLogLevel.valueOf((String) event.get("logLevel")) : null)
                    .userId(event.get("userId") != null ? Long.valueOf(event.get("userId").toString()) : null)
                    .username((String) event.get("username"))
                    .userEmail((String) event.get("userEmail"))
                    .entityType((String) event.get("entityType"))
                    .entityId(event.get("entityId") != null ? Long.valueOf(event.get("entityId").toString()) : null)
                    .action((String) event.get("action"))
                    .description((String) event.get("description"))
                    .oldValues((Map<String, Object>) event.get("oldValues"))
                    .newValues((Map<String, Object>) event.get("newValues"))
                    .ipAddress((String) event.get("ipAddress"))
                    .userAgent((String) event.get("userAgent"))
                    .requestId((String) event.get("requestId"))
                    .sessionId((String) event.get("sessionId"))
                    .organizationId(event.get("organizationId") != null ? Long.valueOf(event.get("organizationId").toString()) : null)
                    .metadata((Map<String, Object>) event.get("metadata"))
                    .isSensitive(event.get("isSensitive") != null ? Boolean.valueOf(event.get("isSensitive").toString()) : false)
                    .build();

            auditLogService.createAuditLog(request);
        } catch (Exception e) {
            log.error("Error processing audit log event", e);
        }
    }
}

