package com.offket.contactservice.dto;

import com.offket.contactservice.model.InteractionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContactInteractionRequest {

    @NotNull(message = "Contact ID is required")
    private Long contactId;

    @NotNull(message = "Interaction type is required")
    private InteractionType interactionType;

    @NotBlank(message = "Subject is required")
    @Size(max = 255, message = "Subject must not exceed 255 characters")
    private String subject;

    private String description;

    @NotNull(message = "Interaction date is required")
    private Instant interactionDate;

    private Integer durationMinutes;

    private String relatedEntityType; // LEAD, DEAL, TASK, etc.

    private Long relatedEntityId;

    private String metadata; // JSON string

    private Boolean isImportant;
}

