package com.offket.auditservice.dto;

import com.offket.auditservice.model.AuditLogLevel;
import com.offket.auditservice.model.AuditLogType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogSearchRequest {
    private AuditLogType logType;
    private AuditLogLevel logLevel;
    private Long userId;
    private String entityType;
    private Long entityId;
    private String action;
    private Long organizationId;
    private Instant startDate;
    private Instant endDate;
    private String ipAddress;
    private Boolean isSensitive;
    private Integer page;
    private Integer size;
    private String sortBy;
    private String sortDirection;
}

