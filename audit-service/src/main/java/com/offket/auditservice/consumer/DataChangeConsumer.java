package com.offket.auditservice.consumer;

import com.offket.auditservice.dto.DataChangeLogRequest;
import com.offket.auditservice.service.DataChangeLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataChangeConsumer {

    private final DataChangeLogService dataChangeLogService;

    @KafkaListener(topics = "${kafka.topics.data-change}", groupId = "audit-service-group")
    public void consumeDataChange(Map<String, Object> event) {
        try {
            log.debug("Received data change event: {}", event);
            
            DataChangeLogRequest request = DataChangeLogRequest.builder()
                    .entityType((String) event.get("entityType"))
                    .entityId(event.get("entityId") != null ? Long.valueOf(event.get("entityId").toString()) : null)
                    .action((String) event.get("action"))
                    .userId(event.get("userId") != null ? Long.valueOf(event.get("userId").toString()) : null)
                    .username((String) event.get("username"))
                    .oldValues((Map<String, Object>) event.get("oldValues"))
                    .newValues((Map<String, Object>) event.get("newValues"))
                    .changedFields((List<String>) event.get("changedFields"))
                    .ipAddress((String) event.get("ipAddress"))
                    .requestId((String) event.get("requestId"))
                    .organizationId(event.get("organizationId") != null ? Long.valueOf(event.get("organizationId").toString()) : null)
                    .isSensitive(event.get("isSensitive") != null ? Boolean.valueOf(event.get("isSensitive").toString()) : false)
                    .changeSummary((String) event.get("changeSummary"))
                    .build();

            dataChangeLogService.logDataChange(request);
        } catch (Exception e) {
            log.error("Error processing data change event", e);
        }
    }
}

