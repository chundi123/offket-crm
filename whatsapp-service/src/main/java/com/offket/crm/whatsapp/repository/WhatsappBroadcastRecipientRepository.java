package com.offket.crm.whatsapp.repository;

import com.offket.crm.whatsapp.model.WhatsappBroadcastRecipient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface WhatsappBroadcastRecipientRepository extends JpaRepository<WhatsappBroadcastRecipient, Long> {
    
    Page<WhatsappBroadcastRecipient> findByBroadcastIdOrderByCreatedAtAsc(Long broadcastId, Pageable pageable);
    
    List<WhatsappBroadcastRecipient> findByBroadcastIdAndStatus(Long broadcastId, String status);
    
    Optional<WhatsappBroadcastRecipient> findByBroadcastIdAndRecipientPhone(Long broadcastId, String recipientPhone);
    
    List<WhatsappBroadcastRecipient> findByStatusOrderByCreatedAtAsc(String status);
    
    @Modifying
    @Transactional
    void deleteByBroadcastId(Long broadcastId);
    
    @Query("SELECT br FROM WhatsappBroadcastRecipient br WHERE br.broadcast.id = :broadcastId AND br.recipientPhone IN :phones")
    List<WhatsappBroadcastRecipient> findByBroadcastIdAndRecipientPhones(@Param("broadcastId") Long broadcastId, @Param("phones") List<String> phones);
    
    @Query("SELECT DISTINCT br.recipientPhone FROM WhatsappBroadcastRecipient br WHERE br.broadcast.id = :broadcastId")
    List<String> findDistinctRecipientPhonesByBroadcastId(@Param("broadcastId") Long broadcastId);
}