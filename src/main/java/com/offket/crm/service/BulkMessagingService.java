package com.offket.crm.service;

import com.offket.crm.model.BulkMessageCampaign;
import com.offket.crm.dto.messaging.BulkMessageRequest;
import com.offket.crm.dto.messaging.BulkMessageResponse;

import java.util.List;

/**
 * Service for managing bulk message campaigns
 */
public interface BulkMessagingService {
    
    /**
     * Create a new bulk message campaign
     */
    BulkMessageResponse createCampaign(BulkMessageRequest request);
    
    /**
     * Start processing a campaign
     */
    void startCampaign(Long campaignId);
    
    /**
     * Pause a running campaign
     */
    void pauseCampaign(Long campaignId);
    
    /**
     * Resume a paused campaign
     */
    void resumeCampaign(Long campaignId);
    
    /**
     * Cancel a campaign
     */
    void cancelCampaign(Long campaignId);
    
    /**
     * Get campaign status
     */
    BulkMessageResponse getCampaignStatus(Long campaignId);
    
    /**
     * Get all campaigns
     */
    List<BulkMessageResponse> getAllCampaigns();
    
    /**
     * Get campaigns by status
     */
    List<BulkMessageResponse> getCampaignsByStatus(BulkMessageCampaign.CampaignStatus status);
    
    /**
     * Update message delivery status from webhook
     */
    void updateMessageDeliveryStatus(String providerMessageId, com.offket.crm.model.MessageStatus status, String errorMessage);
}

