package com.offket.crm.repository;

import com.offket.crm.model.MessageDelivery;
import com.offket.crm.model.MessageStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MessageDeliveryRepository extends JpaRepository<MessageDelivery, Long> {
    
    List<MessageDelivery> findByCampaignId(Long campaignId);
    
    List<MessageDelivery> findByStatus(MessageStatus status);
    
    Optional<MessageDelivery> findByProviderMessageId(String providerMessageId);
    
    @Query("SELECT COUNT(d) FROM MessageDelivery d WHERE d.campaign.id = :campaignId AND d.status = :status")
    Long countByCampaignIdAndStatus(@Param("campaignId") Long campaignId, @Param("status") MessageStatus status);
    
    @Query("SELECT d FROM MessageDelivery d WHERE d.status = 'FAILED' AND d.retryCount < :maxRetries")
    List<MessageDelivery> findFailedMessagesForRetry(@Param("maxRetries") Integer maxRetries);
}

