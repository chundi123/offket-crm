package com.offket.auditservice.dto;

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
public class AdminActionLogResponse {
    private Long id;
    private Long adminUserId;
    private String adminUsername;
    private String actionType;
    private String targetEntityType;
    private Long targetEntityId;
    private String targetUsername;
    private String description;
    private Map<String, Object> details;
    private String ipAddress;
    private String requestId;
    private Long organizationId;
    private Boolean isCritical;
    private Boolean requiresApproval;
    private Long approvedBy;
    private Instant approvedAt;
    private Instant createdAt;
}

