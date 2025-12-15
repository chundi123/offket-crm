package com.offket.aiservice.dto;

import com.offket.aiservice.model.DocumentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentTemplateResponse {
    private Long id;
    private String name;
    private String description;
    private DocumentType documentType;
    private Long organizationId;
    private String templateContent;
    private List<String> variables;
    private Boolean isActive;
    private Boolean isDefault;
    private Instant createdAt;
    private Instant updatedAt;
}

