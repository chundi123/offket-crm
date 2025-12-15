package com.offket.crm.whatsapp.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "whatsapp_broadcasts",
       indexes = {
           @Index(name = "idx_account", columnList = "account_id"),
           @Index(name = "idx_status", columnList = "status"),
           @Index(name = "idx_scheduled_time", columnList = "scheduled_time")
       })
@Getter
@Setter
public class WhatsappBroadcast extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private WhatsappAccount account;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "message_content", columnDefinition = "TEXT", nullable = false)
    private String messageContent;

    @Column(name = "recipient_filters", columnDefinition = "JSON")
    private String recipientFilters;

    @Column(name = "total_recipients")
    private Integer totalRecipients;

    @Column(name = "sent_count")
    private Integer sentCount = 0;

    @Column(name = "delivered_count")
    private Integer deliveredCount = 0;

    @Column(name = "read_count")
    private Integer readCount = 0;

    @Column(name = "failed_count")
    private Integer failedCount = 0;

    @Column(name = "status", nullable = false)
    private String status = "DRAFT"; // DRAFT, SCHEDULED, SENDING, SENT, FAILED

    @Column(name = "scheduled_time")
    private java.time.LocalDateTime scheduledTime;

    @Column(name = "completed_time")
    private java.time.LocalDateTime completedTime;

    @Column(name = "created_by", nullable = false)
    private Long createdBy;

    @Column(name = "updated_by")
    private Long updatedBy;

    @Column(name = "created_at", nullable = false)
    private java.time.LocalDateTime createdAt;

    @Column(name = "updated_at")
    private java.time.LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = java.time.LocalDateTime.now();
        updatedAt = java.time.LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = java.time.LocalDateTime.now();
    }
}