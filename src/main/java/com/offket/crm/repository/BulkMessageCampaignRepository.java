package com.offket.crm.repository;

import com.offket.crm.model.BulkMessageCampaign;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BulkMessageCampaignRepository extends JpaRepository<BulkMessageCampaign, Long> {
    
    List<BulkMessageCampaign> findByStatus(BulkMessageCampaign.CampaignStatus status);
    
    List<BulkMessageCampaign> findByChannel(com.offket.crm.model.MessageChannel channel);
    
    List<BulkMessageCampaign> findByCreatedBy(Long createdBy);
    
    @Query("SELECT c FROM BulkMessageCampaign c WHERE c.status = 'PROCESSING'")
    List<BulkMessageCampaign> findActiveCampaigns();
    
    @Query("SELECT c FROM BulkMessageCampaign c WHERE c.scheduledAt <= CURRENT_TIMESTAMP AND c.status = 'PENDING'")
    List<BulkMessageCampaign> findScheduledCampaigns();
}

