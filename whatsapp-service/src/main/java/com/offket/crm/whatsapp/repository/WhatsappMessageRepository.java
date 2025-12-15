package com.offket.crm.whatsapp.repository;

import com.offket.crm.whatsapp.model.WhatsappMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface WhatsappMessageRepository extends JpaRepository<WhatsappMessage, Long> {
    List<WhatsappMessage> findByChatSessionId(Long chatSessionId);
    List<WhatsappMessage> findByChatSessionIdOrderByCreatedAtAsc(Long chatSessionId);
    Page<WhatsappMessage> findByChatSessionIdOrderByCreatedAtAsc(Long chatSessionId, Pageable pageable);
    List<WhatsappMessage> findByChatSessionIdAndStatusOrderByCreatedAtDesc(Long chatSessionId, String status);
    List<WhatsappMessage> findByFromPhoneNumberOrderByCreatedAtDesc(String fromPhoneNumber);
    List<WhatsappMessage> findByToPhoneNumberOrderByCreatedAtDesc(String toPhoneNumber);
    List<WhatsappMessage> findByFromMeOrderByCreatedAtDesc(Boolean fromMe);
    List<WhatsappMessage> findByStatusOrderByCreatedAtDesc(String status);
    List<WhatsappMessage> findByMessageTypeOrderByCreatedAtDesc(String messageType);
    List<WhatsappMessage> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime start, LocalDateTime end);
    java.util.Optional<WhatsappMessage> findByMessageId(String messageId);
    Page<WhatsappMessage> findByStatusAndRetryCountLessThanOrderByCreatedAtAsc(String status, int retryCount, Pageable pageable);
}