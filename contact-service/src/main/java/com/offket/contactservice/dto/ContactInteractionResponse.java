package com.offket.contactservice.dto;

import com.offket.contactservice.model.InteractionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContactInteractionResponse {

    private Long id;
    private Long contactId;
    private String contactName;
    private InteractionType interactionType;
    private String subject;
    private String description;
    private Instant interactionDate;
    private Integer durationMinutes;
    private Long createdBy;
    private String relatedEntityType;
    private Long relatedEntityId;
    private String metadata;
    private Boolean isImportant;
    private Instant createdAt;
    private Instant updatedAt;
}

