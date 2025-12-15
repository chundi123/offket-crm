package com.offket.crm.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Bulk message campaign for sending messages to multiple recipients
 * Supports WhatsApp, Email, and SMS channels
 */
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "bulk_message_campaigns", indexes = {
    @Index(name = "idx_bulk_campaign_status", columnList = "status"),
    @Index(name = "idx_bulk_campaign_channel", columnList = "channel"),
    @Index(name = "idx_bulk_campaign_created", columnList = "created_at")
})
public class BulkMessageCampaign extends BaseEntity {

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MessageChannel channel; // WHATSAPP, EMAIL, SMS

    @Column(name = "template_id")
    private Long templateId; // Optional template reference

    @Column(name = "message_content", columnDefinition = "TEXT", nullable = false)
    private String messageContent; // Message body or template content

    @Column(name = "subject")
    private String subject; // For email

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CampaignStatus status = CampaignStatus.PENDING;

    @Column(name = "total_recipients", nullable = false)
    private Integer totalRecipients = 0;

    @Column(name = "sent_count", nullable = false)
    private Integer sentCount = 0;

    @Column(name = "delivered_count", nullable = false)
    private Integer deliveredCount = 0;

    @Column(name = "failed_count", nullable = false)
    private Integer failedCount = 0;

    @Column(name = "read_count", nullable = false)
    private Integer readCount = 0;

    @Column(name = "scheduled_at")
    private LocalDateTime scheduledAt; // Optional scheduling

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "created_by", nullable = false)
    private Long createdBy; // User ID who created the campaign

    @Column(name = "batch_size", nullable = false)
    private Integer batchSize = 100; // Messages per batch

    @Column(name = "delay_between_batches", nullable = false)
    private Integer delayBetweenBatches = 1000; // Milliseconds

    @Column(name = "rate_limit_per_minute")
    private Integer rateLimitPerMinute; // Optional rate limiting

    @Column(name = "estimated_cost", precision = 10, scale = 2)
    private java.math.BigDecimal estimatedCost;

    @Column(name = "actual_cost", precision = 10, scale = 2)
    private java.math.BigDecimal actualCost;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    // Recipient filters (stored as JSON)
    @Column(name = "recipient_filters", columnDefinition = "TEXT")
    private String recipientFilters; // JSON: { "leadStatus": "NEW", "dealStage": "PROSPECTING" }

    // One-to-many relationship with message deliveries
    @OneToMany(mappedBy = "campaign", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<MessageDelivery> deliveries = new HashSet<>();

    /**
     * Campaign status enum
     */
    public enum CampaignStatus {
        PENDING,        // Created but not started
        PROCESSING,     // Currently sending messages
        COMPLETED,      // All messages sent
        FAILED,         // Campaign failed
        CANCELLED,      // Cancelled by user
        PAUSED          // Temporarily paused
    }
}

