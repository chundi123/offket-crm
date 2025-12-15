package com.offket.crm.whatsapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class BulkMessageRequestDto {
    
    @NotBlank(message = "Campaign name is required")
    private String campaignName;

    @NotBlank(message = "Template name is required")
    private String templateName;

    @NotBlank(message = "Template language is required")
    private String templateLanguage = "en";

    @NotNull(message = "Recipients are required")
    private List<String> recipients; // Phone numbers or contact IDs

    @NotNull(message = "Template parameters are required")
    private List<Map<String, String>> templateParams; // Parameters for each recipient

    @Min(value = 1, message = "Batch size must be at least 1")
    private Integer batchSize = 100;

    @Min(value = 0, message = "Delay cannot be negative")
    private Long delayBetweenBatchesMs = 1000L;

    private LocalDateTime scheduledAt; // Optional scheduling

    private Long organizationId;

    private Long createdBy;
}

