package com.offket.aiservice.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.offket.aiservice.dto.*;
import com.offket.aiservice.model.DocumentTemplate;
import com.offket.aiservice.model.DocumentType;
import com.offket.aiservice.repository.DocumentTemplateRepository;
import com.offket.aiservice.service.AiClientService;
import com.offket.aiservice.service.DocumentGenerationService;
import com.offket.aiservice.service.ExternalServiceClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentGenerationServiceImpl implements DocumentGenerationService {

    private final DocumentTemplateRepository templateRepository;
    private final ExternalServiceClient externalServiceClient;
    private final AiClientService aiClientService;
    private final ObjectMapper objectMapper;

    @Value("${ai.document-generation.default-template-path:templates/}")
    private String defaultTemplatePath;

    @Value("${ai.openai.model-version:v1}")
    private String modelVersion;

    @Override
    @Transactional
    public DocumentGenerationResponse generateDocument(DocumentGenerationRequest request) {
        log.info("Generating document type: {}, entity: {}", request.getDocumentType(), request.getEntityId());

        // Get template
        DocumentTemplate template = getTemplateForRequest(request);

        // Fetch entity data
        Map<String, Object> entityData = fetchEntityData(request.getEntityType(), request.getEntityId());

        // Merge template variables with request variables
        Map<String, Object> variables = mergeVariables(template, request.getVariables(), entityData);

        // Generate content
        String content = processTemplate(template.getTemplateContent(), variables);

        // Enhance with AI if requested
        if (Boolean.TRUE.equals(request.getUseAI())) {
            content = enhanceContentWithAI(content, request.getDocumentType());
        }

        // Generate document in requested format
        byte[] documentBytes = generateDocumentBytes(content, request.getFormat());

        // Save document (in production, save to file storage)
        String fileName = generateFileName(request.getDocumentType(), request.getFormat());
        String documentUrl = saveDocument(documentBytes, fileName);

        return DocumentGenerationResponse.builder()
                .id(System.currentTimeMillis()) // In production, use proper ID generation
                .documentUrl(documentUrl)
                .fileName(fileName)
                .format(request.getFormat())
                .fileSize((long) documentBytes.length)
                .generatedAt(Instant.now())
                .modelVersion(modelVersion)
                .build();
    }

    @Override
    @Transactional
    public DocumentTemplateResponse createTemplate(DocumentTemplateRequest request) {
        DocumentTemplate template = DocumentTemplate.builder()
                .name(request.getName())
                .description(request.getDescription())
                .documentType(request.getDocumentType())
                .organizationId(request.getOrganizationId())
                .templateContent(request.getTemplateContent())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .isDefault(request.getIsDefault() != null ? request.getIsDefault() : false)
                .build();

        if (request.getVariables() != null) {
            try {
                template.setVariables(objectMapper.writeValueAsString(request.getVariables()));
            } catch (Exception e) {
                log.error("Error serializing variables", e);
            }
        }

        template = templateRepository.save(template);

        return mapTemplateToResponse(template);
    }

    @Override
    @Transactional
    public DocumentTemplateResponse updateTemplate(Long id, DocumentTemplateRequest request) {
        DocumentTemplate template = templateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Template not found: " + id));

        template.setName(request.getName());
        template.setDescription(request.getDescription());
        template.setDocumentType(request.getDocumentType());
        template.setTemplateContent(request.getTemplateContent());
        if (request.getIsActive() != null) template.setIsActive(request.getIsActive());
        if (request.getIsDefault() != null) template.setIsDefault(request.getIsDefault());

        if (request.getVariables() != null) {
            try {
                template.setVariables(objectMapper.writeValueAsString(request.getVariables()));
            } catch (Exception e) {
                log.error("Error serializing variables", e);
            }
        }

        template = templateRepository.save(template);

        return mapTemplateToResponse(template);
    }

    @Override
    public DocumentTemplateResponse getTemplate(Long id) {
        DocumentTemplate template = templateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Template not found: " + id));
        return mapTemplateToResponse(template);
    }

    @Override
    public List<DocumentTemplateResponse> getTemplatesByType(String documentType) {
        DocumentType type = DocumentType.valueOf(documentType.toUpperCase());
        List<DocumentTemplate> templates = templateRepository.findByDocumentTypeAndIsActiveTrue(type);
        return templates.stream()
                .map(this::mapTemplateToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteTemplate(Long id) {
        templateRepository.deleteById(id);
    }

    private DocumentTemplate getTemplateForRequest(DocumentGenerationRequest request) {
        if (request.getTemplateId() != null) {
            return templateRepository.findById(request.getTemplateId())
                    .orElseThrow(() -> new RuntimeException("Template not found: " + request.getTemplateId()));
        }

        // Try to find default template
        DocumentTemplate defaultTemplate = null;
        if (request.getEntityType() != null) {
            // Try organization-specific default
            // For now, use type-based default
        }

        defaultTemplate = templateRepository.findByDocumentTypeAndIsDefaultTrue(request.getDocumentType())
                .orElse(null);

        if (defaultTemplate == null) {
            // Create a basic default template
            return createDefaultTemplate(request.getDocumentType());
        }

        return defaultTemplate;
    }

    private DocumentTemplate createDefaultTemplate(DocumentType documentType) {
        String defaultContent = getDefaultTemplateContent(documentType);
        DocumentTemplate template = DocumentTemplate.builder()
                .name("Default " + documentType.name() + " Template")
                .documentType(documentType)
                .templateContent(defaultContent)
                .isActive(true)
                .isDefault(true)
                .build();
        return templateRepository.save(template);
    }

    private String getDefaultTemplateContent(DocumentType documentType) {
        return switch (documentType) {
            case PROPOSAL -> "Proposal for {{companyName}}\n\nIntroduction: {{introduction}}\n\nServices: {{services}}\n\nPricing: {{pricing}}\n\nThank you!";
            case CONTRACT -> "Contract Agreement\n\nParties: {{parties}}\n\nTerms: {{terms}}\n\nEffective Date: {{effectiveDate}}";
            case QUOTE -> "Quote for {{companyName}}\n\nItems: {{items}}\n\nTotal: {{total}}\n\nValid until: {{validUntil}}";
            default -> "Document Content\n\n{{content}}";
        };
    }

    private Map<String, Object> fetchEntityData(String entityType, Long entityId) {
        if (entityId == null) {
            return new HashMap<>();
        }

        return switch (entityType.toUpperCase()) {
            case "LEAD" -> externalServiceClient.fetchLead(entityId).block();
            case "DEAL" -> externalServiceClient.fetchDeal(entityId).block();
            case "CONTACT" -> externalServiceClient.fetchContact(entityId).block();
            default -> new HashMap<>();
        };
    }

    private Map<String, Object> mergeVariables(DocumentTemplate template, Map<String, Object> requestVars, Map<String, Object> entityData) {
        Map<String, Object> variables = new HashMap<>();

        // Add entity data
        if (entityData != null) {
            variables.putAll(entityData);
        }

        // Add template variables
        if (template.getVariables() != null) {
            try {
                List<String> templateVars = objectMapper.readValue(template.getVariables(), new TypeReference<List<String>>() {});
                for (String var : templateVars) {
                    if (!variables.containsKey(var) && entityData != null) {
                        variables.put(var, entityData.get(var));
                    }
                }
            } catch (Exception e) {
                log.error("Error parsing template variables", e);
            }
        }

        // Override with request variables
        if (requestVars != null) {
            variables.putAll(requestVars);
        }

        return variables;
    }

    private String processTemplate(String templateContent, Map<String, Object> variables) {
        String content = templateContent;
        for (Map.Entry<String, Object> entry : variables.entrySet()) {
            String placeholder = "{{" + entry.getKey() + "}}";
            String value = entry.getValue() != null ? entry.getValue().toString() : "";
            content = content.replace(placeholder, value);
        }
        return content;
    }

    private String enhanceContentWithAI(String content, DocumentType documentType) {
        String prompt = String.format(
                "Enhance this %s document to be more professional and compelling: %s",
                documentType.name(), content.substring(0, Math.min(500, content.length()))
        );
        return aiClientService.generateText(prompt, null, 0.7, 1000);
    }

    private byte[] generateDocumentBytes(String content, String format) {
        return switch (format.toUpperCase()) {
            case "PDF" -> generatePdf(content);
            case "DOCX" -> generateDocx(content);
            case "HTML" -> content.getBytes();
            default -> content.getBytes();
        };
    }

    private byte[] generatePdf(String content) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            String[] lines = content.split("\n");
            for (String line : lines) {
                document.add(new Paragraph(line));
            }

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            log.error("Error generating PDF", e);
            return content.getBytes();
        }
    }

    private byte[] generateDocx(String content) {
        // In production, use Apache POI to generate DOCX
        // For now, return content as bytes
        return content.getBytes();
    }

    private String generateFileName(DocumentType documentType, String format) {
        return documentType.name().toLowerCase() + "_" + UUID.randomUUID().toString().substring(0, 8) + "." + format.toLowerCase();
    }

    private String saveDocument(byte[] documentBytes, String fileName) {
        // In production, save to file storage (S3, Azure Blob, etc.)
        // For now, return a mock URL
        return "/documents/" + fileName;
    }

    private DocumentTemplateResponse mapTemplateToResponse(DocumentTemplate template) {
        List<String> variables = null;
        if (template.getVariables() != null) {
            try {
                variables = objectMapper.readValue(template.getVariables(), new TypeReference<List<String>>() {});
            } catch (Exception e) {
                log.error("Error parsing variables", e);
            }
        }

        return DocumentTemplateResponse.builder()
                .id(template.getId())
                .name(template.getName())
                .description(template.getDescription())
                .documentType(template.getDocumentType())
                .organizationId(template.getOrganizationId())
                .templateContent(template.getTemplateContent())
                .variables(variables)
                .isActive(template.getIsActive())
                .isDefault(template.getIsDefault())
                .createdAt(template.getCreatedAt())
                .updatedAt(template.getUpdatedAt())
                .build();
    }
}

