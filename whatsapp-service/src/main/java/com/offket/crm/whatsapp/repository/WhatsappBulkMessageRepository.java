package com.offket.crm.whatsapp.repository;

import com.offket.crm.whatsapp.model.WhatsappBulkMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WhatsappBulkMessageRepository extends JpaRepository<WhatsappBulkMessage, Long> {
    Optional<WhatsappBulkMessage> findByCampaignId(String campaignId);
    List<WhatsappBulkMessage> findByOrganizationId(Long organizationId);
    List<WhatsappBulkMessage> findByStatus(WhatsappBulkMessage.BulkMessageStatus status);
}

