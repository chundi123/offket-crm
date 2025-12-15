package com.offket.crm.service;

import com.offket.crm.dto.messaging.SendMessageRequest;
import com.offket.crm.dto.messaging.SendMessageResponse;

/**
 * WhatsApp-specific messaging service
 */
public interface WhatsAppMessagingService extends MessagingService {
    SendMessageResponse sendWhatsAppMessage(SendMessageRequest request);
    SendMessageResponse sendWhatsAppTemplate(SendMessageRequest request);
}

