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
@Table(name = "admin_action_logs", indexes = {
    @Index(name = "idx_admin_action_user", columnList = "adminUserId"),
    @Index(name = "idx_admin_action_type", columnList = "actionType"),
    @Index(name = "idx_admin_action_created", columnList = "createdAt"),
    @Index(name = "idx_admin_action_target", columnList = "targetEntityType,targetEntityId")
})
public class AdminActionLog extends BaseEntity {

    @Column(name = "admin_user_id", nullable = false)
    private Long adminUserId;

    @Column(name = "admin_username", nullable = false)
    private String adminUsername;

    @Column(name = "action_type", nullable = false)
    private String actionType; // USER_CREATE, USER_UPDATE, USER_DELETE, ROLE_CHANGE, PERMISSION_GRANT, etc.

    @Column(name = "target_entity_type")
    private String targetEntityType; // USER, ORGANIZATION, etc.

    @Column(name = "target_entity_id")
    private Long targetEntityId;

    @Column(name = "target_username")
    private String targetUsername;

    @Column(name = "description", columnDefinition = "TEXT", nullable = false)
    private String description;

    @Column(name = "details", columnDefinition = "JSON")
    private String details; // Additional details as JSON

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "request_id")
    private String requestId;

    @Column(name = "organization_id")
    private Long organizationId;

    @Column(name = "is_critical")
    @Builder.Default
    private Boolean isCritical = false;

    @Column(name = "requires_approval")
    @Builder.Default
    private Boolean requiresApproval = false;

    @Column(name = "approved_by")
    private Long approvedBy;

    @Column(name = "approved_at")
    private java.time.Instant approvedAt;
}

