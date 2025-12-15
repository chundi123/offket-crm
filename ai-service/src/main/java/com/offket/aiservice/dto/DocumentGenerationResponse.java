package com.offket.aiservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentGenerationResponse {
    private Long id;
    private String documentUrl;
    private String fileName;
    private String format;
    private Long fileSize;
    private Instant generatedAt;
    private String modelVersion;
}

