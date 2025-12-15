package com.offket.crm.whatsapp.service.impl;

import com.offket.crm.whatsapp.dto.WhatsappTemplateDto;
import com.offket.crm.whatsapp.mapper.WhatsappTemplateMapper;
import com.offket.crm.whatsapp.model.WhatsappTemplate;
import com.offket.crm.whatsapp.repository.WhatsappTemplateRepository;
import com.offket.crm.whatsapp.service.WhatsappTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class WhatsappTemplateServiceImpl implements WhatsappTemplateService {

    @Autowired
    private WhatsappTemplateRepository whatsappTemplateRepository;

    @Autowired
    private WhatsappTemplateMapper whatsappTemplateMapper;

    @Override
    public List<WhatsappTemplateDto> getAllTemplates() {
        return whatsappTemplateRepository.findAll().stream()
                .map(whatsappTemplateMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<WhatsappTemplateDto> getTemplatesByAccount(Long accountId) {
        return whatsappTemplateRepository.findByAccountId(accountId).stream()
                .map(whatsappTemplateMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<WhatsappTemplateDto> getTemplateById(Long id) {
        return whatsappTemplateRepository.findById(id)
                .map(whatsappTemplateMapper::toDto);
    }

    @Override
    public Optional<WhatsappTemplateDto> getTemplateByAccountAndName(Long accountId, String name) {
        return whatsappTemplateRepository.findByAccountIdAndName(accountId, name)
                .map(whatsappTemplateMapper::toDto);
    }

    @Override
    public WhatsappTemplateDto createTemplate(WhatsappTemplateDto templateDto) {
        WhatsappTemplate template = whatsappTemplateMapper.toEntity(templateDto);
        // Set the account reference
        // In a real implementation, you would fetch the account entity
        // template.setAccount(account);
        WhatsappTemplate savedTemplate = whatsappTemplateRepository.save(template);
        return whatsappTemplateMapper.toDto(savedTemplate);
    }

    @Override
    public WhatsappTemplateDto updateTemplate(Long id, WhatsappTemplateDto templateDto) {
        Optional<WhatsappTemplate> templateOpt = whatsappTemplateRepository.findById(id);
        if (templateOpt.isPresent()) {
            WhatsappTemplate template = templateOpt.get();
            // Update fields
            template.setName(templateDto.getName());
            template.setCategory(WhatsappTemplate.TemplateCategory.valueOf(templateDto.getCategory()));
            template.setLanguage(templateDto.getLanguage());
            template.setStatus(WhatsappTemplate.TemplateStatus.valueOf(templateDto.getStatus()));
            template.setComponents(templateDto.getComponents());
            template.setRejectedReason(templateDto.getRejectedReason());
            
            WhatsappTemplate updatedTemplate = whatsappTemplateRepository.save(template);
            return whatsappTemplateMapper.toDto(updatedTemplate);
        }
        return null;
    }

    @Override
    public void deleteTemplate(Long id) {
        whatsappTemplateRepository.deleteById(id);
    }

    @Override
    public Optional<WhatsappTemplate> getTemplateEntityById(Long id) {
        return whatsappTemplateRepository.findById(id);
    }
}