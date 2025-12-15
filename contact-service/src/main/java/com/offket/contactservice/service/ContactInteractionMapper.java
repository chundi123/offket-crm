package com.offket.contactservice.service;

import com.offket.contactservice.dto.ContactInteractionRequest;
import com.offket.contactservice.dto.ContactInteractionResponse;
import com.offket.contactservice.model.Contact;
import com.offket.contactservice.model.ContactInteraction;
import org.springframework.stereotype.Component;

@Component
public class ContactInteractionMapper {

    public ContactInteraction toEntity(ContactInteractionRequest request, Contact contact) {
        return ContactInteraction.builder()
                .contact(contact)
                .interactionType(request.getInteractionType())
                .subject(request.getSubject())
                .description(request.getDescription())
                .interactionDate(request.getInteractionDate())
                .durationMinutes(request.getDurationMinutes())
                .relatedEntityType(request.getRelatedEntityType())
                .relatedEntityId(request.getRelatedEntityId())
                .metadata(request.getMetadata())
                .isImportant(request.getIsImportant() != null ? request.getIsImportant() : false)
                .build();
    }

    public ContactInteractionResponse toResponse(ContactInteraction interaction) {
        return ContactInteractionResponse.builder()
                .id(interaction.getId())
                .contactId(interaction.getContact().getId())
                .contactName(interaction.getContact().getName())
                .interactionType(interaction.getInteractionType())
                .subject(interaction.getSubject())
                .description(interaction.getDescription())
                .interactionDate(interaction.getInteractionDate())
                .durationMinutes(interaction.getDurationMinutes())
                .createdBy(interaction.getCreatedBy())
                .relatedEntityType(interaction.getRelatedEntityType())
                .relatedEntityId(interaction.getRelatedEntityId())
                .metadata(interaction.getMetadata())
                .isImportant(interaction.getIsImportant())
                .createdAt(interaction.getCreatedAt())
                .updatedAt(interaction.getUpdatedAt())
                .build();
    }
}

