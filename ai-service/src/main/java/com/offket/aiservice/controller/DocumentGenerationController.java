package com.offket.aiservice.controller;

import com.offket.aiservice.dto.DocumentGenerationRequest;
import com.offket.aiservice.dto.DocumentGenerationResponse;
import com.offket.aiservice.dto.DocumentTemplateRequest;
import com.offket.aiservice.dto.DocumentTemplateResponse;
import com.offket.aiservice.service.DocumentGenerationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Document Generation", description = "AI-powered document generation APIs")
@RestController
@RequestMapping("/api/ai/documents")
@RequiredArgsConstructor
public class DocumentGenerationController {

    private final DocumentGenerationService documentGenerationService;

    @Operation(summary = "Generate document")
    @PostMapping("/generate")
    public ResponseEntity<DocumentGenerationResponse> generateDocument(@RequestBody DocumentGenerationRequest request) {
        DocumentGenerationResponse response = documentGenerationService.generateDocument(request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Create document template")
    @PostMapping("/templates")
    public ResponseEntity<DocumentTemplateResponse> createTemplate(@RequestBody DocumentTemplateRequest request) {
        DocumentTemplateResponse response = documentGenerationService.createTemplate(request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Update document template")
    @PutMapping("/templates/{id}")
    public ResponseEntity<DocumentTemplateResponse> updateTemplate(
            @PathVariable Long id,
            @RequestBody DocumentTemplateRequest request) {
        DocumentTemplateResponse response = documentGenerationService.updateTemplate(id, request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get document template")
    @GetMapping("/templates/{id}")
    public ResponseEntity<DocumentTemplateResponse> getTemplate(@PathVariable Long id) {
        DocumentTemplateResponse response = documentGenerationService.getTemplate(id);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get templates by type")
    @GetMapping("/templates/type/{documentType}")
    public ResponseEntity<List<DocumentTemplateResponse>> getTemplatesByType(@PathVariable String documentType) {
        List<DocumentTemplateResponse> responses = documentGenerationService.getTemplatesByType(documentType);
        return ResponseEntity.ok(responses);
    }

    @Operation(summary = "Delete document template")
    @DeleteMapping("/templates/{id}")
    public ResponseEntity<Void> deleteTemplate(@PathVariable Long id) {
        documentGenerationService.deleteTemplate(id);
        return ResponseEntity.noContent().build();
    }
}

