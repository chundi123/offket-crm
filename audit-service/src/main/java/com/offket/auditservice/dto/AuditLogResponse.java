package com.offket.auditservice.dto;

import com.offket.auditservice.model.AuditLogLevel;
import com.offket.auditservice.model.AuditLogType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogResponse {
    private Long id;
    private AuditLogType logType;
    private AuditLogLevel logLevel;
    private Long userId;
    private String username;
    private String userEmail;
    private String entityType;
    private Long entityId;
    private String action;
    private String description;
    private Map<String, Object> oldValues;
    private Map<String, Object> newValues;
    private String ipAddress;
    private String userAgent;
    private String requestId;
    private String sessionId;
    private Long organizationId;
    private Map<String, Object> metadata;
    private Boolean isSensitive;
    private Instant createdAt;
}

