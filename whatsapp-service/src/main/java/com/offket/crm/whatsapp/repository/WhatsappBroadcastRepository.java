package com.offket.crm.whatsapp.repository;

import com.offket.crm.whatsapp.model.WhatsappBroadcast;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface WhatsappBroadcastRepository extends JpaRepository<WhatsappBroadcast, Long> {
    
    Page<WhatsappBroadcast> findByAccountIdOrderByCreatedAtDesc(Long accountId, Pageable pageable);
    
    List<WhatsappBroadcast> findByStatusAndScheduledTimeBefore(String status, LocalDateTime scheduledTime);
    
    @Query("SELECT COUNT(br) FROM WhatsappBroadcastRecipient br WHERE br.broadcast.id = :broadcastId")
    Long countRecipientsByBroadcastId(@Param("broadcastId") Long broadcastId);
    
    @Query("SELECT COUNT(br) FROM WhatsappBroadcastRecipient br WHERE br.broadcast.id = :broadcastId AND br.status = 'SENT'")
    Long countSentRecipientsByBroadcastId(@Param("broadcastId") Long broadcastId);
    
    @Query("SELECT COUNT(br) FROM WhatsappBroadcastRecipient br WHERE br.broadcast.id = :broadcastId AND br.status = 'DELIVERED'")
    Long countDeliveredRecipientsByBroadcastId(@Param("broadcastId") Long broadcastId);
    
    @Query("SELECT COUNT(br) FROM WhatsappBroadcastRecipient br WHERE br.broadcast.id = :broadcastId AND br.status = 'READ'")
    Long countReadRecipientsByBroadcastId(@Param("broadcastId") Long broadcastId);
    
    @Query("SELECT COUNT(br) FROM WhatsappBroadcastRecipient br WHERE br.broadcast.id = :broadcastId AND br.status = 'FAILED'")
    Long countFailedRecipientsByBroadcastId(@Param("broadcastId") Long broadcastId);
}