package com.offket.aiservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "auto_replies", indexes = {
    @Index(name = "idx_auto_replies_ticket_id", columnList = "ticketId"),
    @Index(name = "idx_auto_replies_status", columnList = "status"),
    @Index(name = "idx_auto_replies_created", columnList = "createdAt")
})
public class AutoReply extends BaseEntity {

    @Column(name = "ticket_id", nullable = false)
    private Long ticketId;

    @Column(name = "original_message", columnDefinition = "TEXT", nullable = false)
    private String originalMessage;

    @Column(name = "generated_reply", columnDefinition = "TEXT", nullable = false)
    private String generatedReply;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AutoReplyStatus status;

    @Column(name = "confidence_score")
    private Double confidenceScore; // 0-1

    @Column(name = "tone")
    private String tone; // professional, friendly, formal, etc.

    @Column(name = "model_version")
    private String modelVersion;

    @Column(name = "user_approved")
    private Boolean userApproved;

    @Column(name = "approved_at")
    private Instant approvedAt;

    @Column(name = "sent_at")
    private Instant sentAt;
}

