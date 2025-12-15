package com.offket.crm.whatsapp.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "whatsapp_message_deliveries",
       indexes = {
           @Index(name = "idx_message_id", columnList = "message_id"),
           @Index(name = "idx_status", columnList = "status"),
           @Index(name = "idx_timestamp", columnList = "timestamp"),
           @Index(name = "idx_recipient", columnList = "recipient_phone")
       })
@Getter
@Setter
public class WhatsappMessageDelivery extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "message_id", nullable = false, unique = true)
    private String messageId; // WhatsApp API message ID

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "whatsapp_message_id")
    private WhatsappMessage whatsappMessage;

    @Column(name = "recipient_phone", nullable = false)
    private String recipientPhone;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private DeliveryStatus status;

    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;

    @Column(name = "read_at")
    private LocalDateTime readAt;

    @Column(name = "error_code")
    private String errorCode;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "pricing_model")
    private String pricingModel; // FIXED, TIERED

    @Column(name = "pricing_category")
    private String pricingCategory; // AUTHENTICATION, MARKETING, UTILITY, SERVICE

    @Column(name = "conversation_id")
    private String conversationId;

    @Column(name = "conversation_origin_type")
    private String conversationOriginType; // business_initiated, user_initiated

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (timestamp == null) {
            timestamp = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum DeliveryStatus {
        SENT, DELIVERED, READ, FAILED, REJECTED
    }
}

