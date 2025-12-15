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
@Table(name = "audit_logs", indexes = {
    @Index(name = "idx_audit_logs_type", columnList = "logType"),
    @Index(name = "idx_audit_logs_user", columnList = "userId"),
    @Index(name = "idx_audit_logs_entity", columnList = "entityType,entityId"),
    @Index(name = "idx_audit_logs_created", columnList = "createdAt"),
    @Index(name = "idx_audit_logs_level", columnList = "logLevel")
})
public class AuditLog extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = "log_type", nullable = false)
    private AuditLogType logType;

    @Enumerated(EnumType.STRING)
    @Column(name = "log_level", nullable = false)
    @Builder.Default
    private AuditLogLevel logLevel = AuditLogLevel.INFO;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "username")
    private String username;

    @Column(name = "user_email")
    private String userEmail;

    @Column(name = "entity_type")
    private String entityType; // LEAD, DEAL, CONTACT, etc.

    @Column(name = "entity_id")
    private Long entityId;

    @Column(name = "action", nullable = false)
    private String action; // CREATE, UPDATE, DELETE, LOGIN, etc.

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "old_values", columnDefinition = "JSON")
    private String oldValues; // JSON representation of old values

    @Column(name = "new_values", columnDefinition = "JSON")
    private String newValues; // JSON representation of new values

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "user_agent")
    private String userAgent;

    @Column(name = "request_id")
    private String requestId; // For tracing requests

    @Column(name = "session_id")
    private String sessionId;

    @Column(name = "organization_id")
    private Long organizationId;

    @Column(name = "metadata", columnDefinition = "JSON")
    private String metadata; // Additional metadata as JSON

    @Column(name = "is_sensitive")
    @Builder.Default
    private Boolean isSensitive = false;
}

