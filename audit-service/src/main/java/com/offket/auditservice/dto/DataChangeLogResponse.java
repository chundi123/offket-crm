package com.offket.auditservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataChangeLogResponse {
    private Long id;
    private String entityType;
    private Long entityId;
    private String action;
    private Long userId;
    private String username;
    private Map<String, Object> oldValues;
    private Map<String, Object> newValues;
    private List<String> changedFields;
    private String ipAddress;
    private String requestId;
    private Long organizationId;
    private Boolean isSensitive;
    private String changeSummary;
    private Instant createdAt;
}

