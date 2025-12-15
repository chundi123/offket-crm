package com.offket.crm.whatsapp.repository;

import com.offket.crm.whatsapp.model.WhatsappWebhook;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WhatsappWebhookRepository extends JpaRepository<WhatsappWebhook, Long> {

}