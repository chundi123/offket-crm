package com.offket.crm.whatsapp.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "whatsapp_bulk_messages",
       indexes = {
           @Index(name = "idx_campaign_id", columnList = "campaign_id"),
           @Index(name = "idx_status", columnList = "status"),
           @Index(name = "idx_created_at", columnList = "created_at")
       })
@Getter
@Setter
public class WhatsappBulkMessage extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "campaign_id", nullable = false)
    private String campaignId; // Unique campaign identifier

    @Column(name = "campaign_name")
    private String campaignName;

    @Column(name = "template_name", nullable = false)
    private String templateName;

    @Column(name = "template_language", nullable = false)
    private String templateLanguage = "en";

    @Column(name = "template_params", columnDefinition = "JSON")
    private String templateParams; // JSON array of parameters for each recipient

    @Column(name = "recipients", columnDefinition = "JSON", nullable = false)
    private String recipients; // JSON array of phone numbers or contact IDs

    @Column(name = "total_recipients", nullable = false)
    private Integer totalRecipients;

    @Column(name = "sent_count", nullable = false)
    private Integer sentCount = 0;

    @Column(name = "delivered_count", nullable = false)
    private Integer deliveredCount = 0;

    @Column(name = "read_count", nullable = false)
    private Integer readCount = 0;

    @Column(name = "failed_count", nullable = false)
    private Integer failedCount = 0;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private BulkMessageStatus status = BulkMessageStatus.PENDING;

    @Column(name = "scheduled_at")
    private LocalDateTime scheduledAt;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "batch_size", nullable = false)
    private Integer batchSize = 100; // Messages per batch

    @Column(name = "delay_between_batches_ms", nullable = false)
    private Long delayBetweenBatchesMs = 1000L; // Delay in milliseconds

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "organization_id")
    private Long organizationId;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum BulkMessageStatus {
        PENDING, PROCESSING, COMPLETED, FAILED, CANCELLED
    }
}

