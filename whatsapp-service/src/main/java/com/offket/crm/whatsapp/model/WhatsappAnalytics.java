package com.offket.crm.whatsapp.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "whatsapp_analytics",
       indexes = {
           @Index(name = "idx_date", columnList = "date"),
           @Index(name = "idx_account", columnList = "account_id"),
           @Index(name = "idx_organization", columnList = "organization_id")
       })
@Getter
@Setter
public class WhatsappAnalytics extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    private WhatsappAccount account;

    @Column(name = "organization_id")
    private Long organizationId;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    // Message Statistics
    @Column(name = "messages_sent", nullable = false)
    private Integer messagesSent = 0;

    @Column(name = "messages_delivered", nullable = false)
    private Integer messagesDelivered = 0;

    @Column(name = "messages_read", nullable = false)
    private Integer messagesRead = 0;

    @Column(name = "messages_failed", nullable = false)
    private Integer messagesFailed = 0;

    @Column(name = "messages_rejected", nullable = false)
    private Integer messagesRejected = 0;

    // Template Statistics
    @Column(name = "template_messages_sent", nullable = false)
    private Integer templateMessagesSent = 0;

    @Column(name = "template_messages_delivered", nullable = false)
    private Integer templateMessagesDelivered = 0;

    @Column(name = "template_messages_read", nullable = false)
    private Integer templateMessagesRead = 0;

    // Conversation Statistics
    @Column(name = "conversations_started", nullable = false)
    private Integer conversationsStarted = 0;

    @Column(name = "conversations_closed", nullable = false)
    private Integer conversationsClosed = 0;

    @Column(name = "active_conversations", nullable = false)
    private Integer activeConversations = 0;

    // Response Statistics
    @Column(name = "avg_response_time_seconds")
    private Double avgResponseTimeSeconds;

    @Column(name = "first_response_time_seconds")
    private Double firstResponseTimeSeconds;

    // Cost Statistics
    @Column(name = "total_cost", precision = 10, scale = 2)
    private java.math.BigDecimal totalCost;

    @Column(name = "cost_per_message", precision = 10, scale = 4)
    private java.math.BigDecimal costPerMessage;

    // Engagement Statistics
    @Column(name = "delivery_rate", precision = 5, scale = 2)
    private java.math.BigDecimal deliveryRate; // Percentage

    @Column(name = "read_rate", precision = 5, scale = 2)
    private java.math.BigDecimal readRate; // Percentage

    @Column(name = "response_rate", precision = 5, scale = 2)
    private java.math.BigDecimal responseRate; // Percentage

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (date == null) {
            date = LocalDate.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

