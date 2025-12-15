package com.offket.auditservice.dto;

import com.offket.auditservice.model.LoginStatus;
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
public class LoginEventResponse {
    private Long id;
    private Long userId;
    private String username;
    private String userEmail;
    private LoginStatus status;
    private String ipAddress;
    private String userAgent;
    private Map<String, Object> deviceInfo;
    private String location;
    private String failureReason;
    private String sessionId;
    private Long loginDurationSeconds;
    private Long organizationId;
    private Boolean isSuspicious;
    private String suspiciousReason;
    private Instant createdAt;
}

