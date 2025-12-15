package com.offket.notificationservice.model;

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
@Table(name = "notification_templates", indexes = {
    @Index(name = "idx_templates_type", columnList = "type"),
    @Index(name = "idx_templates_channel", columnList = "channel"),
    @Index(name = "idx_templates_active", columnList = "isActive")
})
public class NotificationTemplate extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String code; // e.g., "TASK_ASSIGNED_EMAIL", "SLA_WARNING_SMS"

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationChannel channel;

    @Column(nullable = false)
    private String subject; // For email, SMS title, etc.

    @Column(columnDefinition = "TEXT", nullable = false)
    private String body; // Template body with placeholders like {{name}}, {{taskTitle}}

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "organization_id")
    private Long organizationId;
}

