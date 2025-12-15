package com.offket.crm.whatsapp.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "whatsapp_broadcast_recipients",
       indexes = {
           @Index(name = "idx_broadcast", columnList = "broadcast_id"),
           @Index(name = "idx_recipient", columnList = "recipient_wa_id"),
           @Index(name = "idx_status", columnList = "status")
       })
@Getter
@Setter
public class WhatsappBroadcastRecipient extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "broadcast_id", nullable = false)
    private WhatsappBroadcast broadcast;

    @Column(name = "recipient_wa_id", nullable = false)
    private String recipientWaId;

    @Column(name = "recipient_phone", nullable = false)
    private String recipientPhone;

    @Column(name = "recipient_name")
    private String recipientName;

    @Column(name = "entity_type")
    private String entityType; // LEAD, CONTACT, DEAL, TICKET

    @Column(name = "entity_id")
    private Long entityId;

    @Column(name = "message_id")
    private String messageId;

    @Column(name = "status", nullable = false)
    private String status = "PENDING"; // PENDING, SENT, DELIVERED, READ, FAILED

    @Column(name = "failure_reason")
    private String failureReason;

    @Column(name = "sent_at")
    private java.time.LocalDateTime sentAt;

    @Column(name = "delivered_at")
    private java.time.LocalDateTime deliveredAt;

    @Column(name = "read_at")
    private java.time.LocalDateTime readAt;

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