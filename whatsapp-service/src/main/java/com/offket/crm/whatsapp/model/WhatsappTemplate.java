package com.offket.crm.whatsapp.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "whatsapp_templates",
       indexes = {
           @Index(name = "idx_account_template", columnList = "account_id, name"),
           @Index(name = "idx_status", columnList = "status"),
           @Index(name = "idx_category", columnList = "category")
       })
@Getter
@Setter
public class WhatsappTemplate extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private WhatsappAccount account;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "category", nullable = false)
    @Enumerated(EnumType.STRING)
    private TemplateCategory category;

    @Column(name = "language", nullable = false)
    private String language = "en_US";

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private TemplateStatus status = TemplateStatus.PENDING;

    @Column(name = "components", columnDefinition = "JSON")
    private String components;

    @Column(name = "rejected_reason")
    private String rejectedReason;

    @Column(name = "example_payload", columnDefinition = "TEXT")
    private String examplePayload;

    @Column(name = "quality_score")
    private String qualityScore;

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

    public enum TemplateCategory {
        AUTHENTICATION, MARKETING, UTILITY
    }

    public enum TemplateStatus {
        APPROVED, PENDING, REJECTED, PAUSED, DISABLED
    }
}