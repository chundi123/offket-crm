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
@Table(name = "data_change_logs", indexes = {
    @Index(name = "idx_data_change_entity", columnList = "entityType,entityId"),
    @Index(name = "idx_data_change_user", columnList = "userId"),
    @Index(name = "idx_data_change_action", columnList = "action"),
    @Index(name = "idx_data_change_created", columnList = "createdAt")
})
public class DataChangeLog extends BaseEntity {

    @Column(name = "entity_type", nullable = false)
    private String entityType; // LEAD, DEAL, CONTACT, TICKET, etc.

    @Column(name = "entity_id", nullable = false)
    private Long entityId;

    @Column(name = "action", nullable = false)
    private String action; // CREATE, UPDATE, DELETE

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "username")
    private String username;

    @Column(name = "old_values", columnDefinition = "LONGTEXT")
    private String oldValues; // JSON representation

    @Column(name = "new_values", columnDefinition = "LONGTEXT")
    private String newValues; // JSON representation

    @Column(name = "changed_fields", columnDefinition = "JSON")
    private String changedFields; // Array of field names that changed

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "request_id")
    private String requestId;

    @Column(name = "organization_id")
    private Long organizationId;

    @Column(name = "is_sensitive")
    @Builder.Default
    private Boolean isSensitive = false;

    @Column(name = "change_summary", columnDefinition = "TEXT")
    private String changeSummary; // Human-readable summary
}

