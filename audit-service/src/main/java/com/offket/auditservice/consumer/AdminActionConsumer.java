package com.offket.auditservice.consumer;

import com.offket.auditservice.dto.AdminActionLogRequest;
import com.offket.auditservice.service.AdminActionLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminActionConsumer {

    private final AdminActionLogService adminActionLogService;

    @KafkaListener(topics = "${kafka.topics.admin-action}", groupId = "audit-service-group")
    public void consumeAdminAction(Map<String, Object> event) {
        try {
            log.debug("Received admin action event: {}", event);
            
            AdminActionLogRequest request = AdminActionLogRequest.builder()
                    .adminUserId(event.get("adminUserId") != null ? Long.valueOf(event.get("adminUserId").toString()) : null)
                    .adminUsername((String) event.get("adminUsername"))
                    .actionType((String) event.get("actionType"))
                    .targetEntityType((String) event.get("targetEntityType"))
                    .targetEntityId(event.get("targetEntityId") != null ? Long.valueOf(event.get("targetEntityId").toString()) : null)
                    .targetUsername((String) event.get("targetUsername"))
                    .description((String) event.get("description"))
                    .details((Map<String, Object>) event.get("details"))
                    .ipAddress((String) event.get("ipAddress"))
                    .requestId((String) event.get("requestId"))
                    .organizationId(event.get("organizationId") != null ? Long.valueOf(event.get("organizationId").toString()) : null)
                    .isCritical(event.get("isCritical") != null ? Boolean.valueOf(event.get("isCritical").toString()) : false)
                    .requiresApproval(event.get("requiresApproval") != null ? Boolean.valueOf(event.get("requiresApproval").toString()) : false)
                    .build();

            adminActionLogService.logAdminAction(request);
        } catch (Exception e) {
            log.error("Error processing admin action event", e);
        }
    }
}

