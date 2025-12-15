package com.offket.aiservice.dto;

import com.offket.aiservice.model.DocumentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentGenerationRequest {
    private DocumentType documentType;
    private Long templateId;
    private Long entityId; // Lead, Deal, Contact ID
    private String entityType; // LEAD, DEAL, CONTACT
    private Map<String, Object> variables;
    private String format; // PDF, DOCX, HTML
    private Boolean useAI; // Use AI to enhance content
}

