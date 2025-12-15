package com.offket.crm.whatsapp.repository;

import com.offket.crm.whatsapp.model.WhatsappChatSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WhatsappChatSessionRepository extends JpaRepository<WhatsappChatSession, Long> {
    Optional<WhatsappChatSession> findByPhoneNumber(String phoneNumber);
    Optional<WhatsappChatSession> findByWaPhone(String waPhone);
}