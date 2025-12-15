package com.offket.aiservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "document_templates", indexes = {
    @Index(name = "idx_templates_type", columnList = "documentType"),
    @Index(name = "idx_templates_org", columnList = "organizationId")
})
public class DocumentTemplate extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false)
    private DocumentType documentType;

    @Column(name = "organization_id")
    private Long organizationId;

    @Column(name = "template_content", columnDefinition = "LONGTEXT", nullable = false)
    private String templateContent; // Template with placeholders

    @Column(columnDefinition = "JSON")
    private String variables; // JSON array of variable names

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "is_default")
    @Builder.Default
    private Boolean isDefault = false;
}

