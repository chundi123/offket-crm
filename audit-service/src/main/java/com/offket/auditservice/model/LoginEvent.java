package com.offket.auditservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "login_events", indexes = {
    @Index(name = "idx_login_events_user", columnList = "userId"),
    @Index(name = "idx_login_events_status", columnList = "status"),
    @Index(name = "idx_login_events_created", columnList = "createdAt"),
    @Index(name = "idx_login_events_ip", columnList = "ipAddress")
})
public class LoginEvent extends BaseEntity {

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "username", nullable = false)
    private String username;

    @Column(name = "user_email")
    private String userEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LoginStatus status;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "user_agent")
    private String userAgent;

    @Column(name = "device_info", columnDefinition = "JSON")
    private String deviceInfo;

    @Column(name = "location")
    private String location; // City, Country

    @Column(name = "failure_reason", columnDefinition = "TEXT")
    private String failureReason; // If login failed

    @Column(name = "session_id")
    private String sessionId;

    @Column(name = "login_duration_seconds")
    private Long loginDurationSeconds; // For logout events

    @Column(name = "organization_id")
    private Long organizationId;

    @Column(name = "is_suspicious")
    @Builder.Default
    private Boolean isSuspicious = false;

    @Column(name = "suspicious_reason", columnDefinition = "TEXT")
    private String suspiciousReason;
}

