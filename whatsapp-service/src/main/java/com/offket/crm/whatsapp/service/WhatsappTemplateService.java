package com.offket.crm.whatsapp.service;

import com.offket.crm.whatsapp.dto.WhatsappTemplateDto;
import com.offket.crm.whatsapp.model.WhatsappTemplate;

import java.util.List;
import java.util.Optional;

public interface WhatsappTemplateService {
    List<WhatsappTemplateDto> getAllTemplates();
    List<WhatsappTemplateDto> getTemplatesByAccount(Long accountId);
    Optional<WhatsappTemplateDto> getTemplateById(Long id);
    Optional<WhatsappTemplateDto> getTemplateByAccountAndName(Long accountId, String name);
    WhatsappTemplateDto createTemplate(WhatsappTemplateDto templateDto);
    WhatsappTemplateDto updateTemplate(Long id, WhatsappTemplateDto templateDto);
    void deleteTemplate(Long id);
    Optional<WhatsappTemplate> getTemplateEntityById(Long id);
}