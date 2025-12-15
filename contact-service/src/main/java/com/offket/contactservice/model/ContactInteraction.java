package com.offket.contactservice.model;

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
@Table(name = "contact_interactions", indexes = {
    @Index(name = "idx_interactions_contact", columnList = "contact_id"),
    @Index(name = "idx_interactions_type", columnList = "interaction_type"),
    @Index(name = "idx_interactions_created", columnList = "created_at"),
    @Index(name = "idx_interactions_user", columnList = "created_by")
})
public class ContactInteraction extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contact_id", nullable = false)
    private Contact contact;

    @Enumerated(EnumType.STRING)
    @Column(name = "interaction_type", nullable = false)
    private InteractionType interactionType;

    @Column(nullable = false)
    private String subject;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "interaction_date", nullable = false)
    private Instant interactionDate;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "related_entity_type", length = 50)
    private String relatedEntityType; // LEAD, DEAL, TASK, etc.

    @Column(name = "related_entity_id")
    private Long relatedEntityId;

    @Column(columnDefinition = "JSON")
    private String metadata; // JSON for additional data

    @Column(name = "is_important")
    @Builder.Default
    private Boolean isImportant = false;
}

