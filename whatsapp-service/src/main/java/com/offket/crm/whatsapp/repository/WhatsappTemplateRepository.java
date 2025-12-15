package com.offket.crm.whatsapp.repository;

import com.offket.crm.whatsapp.model.WhatsappTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WhatsappTemplateRepository extends JpaRepository<WhatsappTemplate, Long> {
    List<WhatsappTemplate> findByAccountId(Long accountId);
    Optional<WhatsappTemplate> findByAccountIdAndName(Long accountId, String name);
    List<WhatsappTemplate> findByAccountIdAndCategory(Long accountId, WhatsappTemplate.TemplateCategory category);
    List<WhatsappTemplate> findByAccountIdAndStatus(Long accountId, WhatsappTemplate.TemplateStatus status);
}