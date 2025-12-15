package com.offket.crm.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * Individual message delivery record
 * Tracks each message sent in a bulk campaign
 */
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "message_deliveries", indexes = {
    @Index(name = "idx_delivery_campaign", columnList = "campaign_id"),
    @Index(name = "idx_delivery_status", columnList = "status"),
    @Index(name = "idx_delivery_recipient", columnList = "recipient_id"),
    @Index(name = "idx_delivery_channel", columnList = "channel")
})
public class MessageDelivery extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id", nullable = false)
    private BulkMessageCampaign campaign;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MessageChannel channel;

    @Column(name = "recipient_id")
    private Long recipientId; // Lead, Contact, or User ID

    @Column(name = "recipient_type", length = 50)
    private String recipientType; // LEAD, CONTACT, USER

    @Column(name = "recipient_email", length = 255)
    private String recipientEmail;

    @Column(name = "recipient_phone", length = 50)
    private String recipientPhone;

    @Column(name = "recipient_name", length = 255)
    private String recipientName;

    @Column(name = "message_content", columnDefinition = "TEXT")
    private String messageContent; // Final rendered message

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MessageStatus status = MessageStatus.PENDING;

    @Column(name = "provider_message_id", length = 255)
    private String providerMessageId; // External provider's message ID

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;

    @Column(name = "read_at")
    private LocalDateTime readAt;

    @Column(name = "failed_at")
    private LocalDateTime failedAt;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "retry_count", nullable = false)
    private Integer retryCount = 0;

    @Column(name = "cost", precision = 10, scale = 4)
    private java.math.BigDecimal cost; // Individual message cost

    @Column(name = "metadata", columnDefinition = "TEXT")
    private String metadata; // JSON for additional data
}

