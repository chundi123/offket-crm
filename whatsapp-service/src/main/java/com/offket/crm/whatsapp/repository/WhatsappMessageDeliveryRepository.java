package com.offket.crm.whatsapp.repository;

import com.offket.crm.whatsapp.model.WhatsappMessageDelivery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface WhatsappMessageDeliveryRepository extends JpaRepository<WhatsappMessageDelivery, Long> {
    Optional<WhatsappMessageDelivery> findByMessageId(String messageId);
    List<WhatsappMessageDelivery> findByRecipientPhone(String recipientPhone);
    List<WhatsappMessageDelivery> findByStatus(WhatsappMessageDelivery.DeliveryStatus status);
    List<WhatsappMessageDelivery> findByTimestampBetween(LocalDateTime start, LocalDateTime end);
    
    @Query("SELECT COUNT(d) FROM WhatsappMessageDelivery d WHERE d.status = :status AND d.timestamp >= :startDate")
    Long countByStatusAndTimestampAfter(WhatsappMessageDelivery.DeliveryStatus status, LocalDateTime startDate);
}

