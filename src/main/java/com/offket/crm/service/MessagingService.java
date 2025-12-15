package com.offket.crm.service;

import com.offket.crm.model.MessageChannel;
import com.offket.crm.model.MessageStatus;
import com.offket.crm.dto.messaging.SendMessageRequest;
import com.offket.crm.dto.messaging.SendMessageResponse;

import java.util.List;
import java.util.Map;

/**
 * Unified messaging service interface
 * Supports WhatsApp, Email, and SMS channels
 */
public interface MessagingService {
    
    /**
     * Send a single message
     */
    SendMessageResponse sendMessage(SendMessageRequest request);
    
    /**
     * Send bulk messages
     * @param channel Message channel (WHATSAPP, EMAIL, SMS)
     * @param recipients List of recipient information
     * @param messageContent Message content
     * @param templateId Optional template ID
     * @param metadata Additional metadata
     * @return Campaign ID
     */
    Long sendBulkMessages(
        MessageChannel channel,
        List<Map<String, Object>> recipients,
        String messageContent,
        Long templateId,
        Map<String, Object> metadata
    );
    
    /**
     * Get message delivery status
     */
    MessageStatus getDeliveryStatus(String providerMessageId, MessageChannel channel);
    
    /**
     * Check if channel is available/configured
     */
    boolean isChannelAvailable(MessageChannel channel);
    
    /**
     * Get estimated cost for sending messages
     */
    java.math.BigDecimal estimateCost(MessageChannel channel, int messageCount);
}

