package com.offket.aiservice.service;

import com.offket.aiservice.dto.DocumentGenerationRequest;
import com.offket.aiservice.dto.DocumentGenerationResponse;
import com.offket.aiservice.dto.DocumentTemplateRequest;
import com.offket.aiservice.dto.DocumentTemplateResponse;

import java.util.List;

public interface DocumentGenerationService {
    DocumentGenerationResponse generateDocument(DocumentGenerationRequest request);
    DocumentTemplateResponse createTemplate(DocumentTemplateRequest request);
    DocumentTemplateResponse updateTemplate(Long id, DocumentTemplateRequest request);
    DocumentTemplateResponse getTemplate(Long id);
    List<DocumentTemplateResponse> getTemplatesByType(String documentType);
    void deleteTemplate(Long id);
}

