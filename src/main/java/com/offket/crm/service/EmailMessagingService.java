package com.offket.crm.service;

import com.offket.crm.dto.messaging.SendMessageRequest;
import com.offket.crm.dto.messaging.SendMessageResponse;

/**
 * Email-specific messaging service
 */
public interface EmailMessagingService extends MessagingService {
    SendMessageResponse sendEmail(SendMessageRequest request);
    SendMessageResponse sendBulkEmail(java.util.List<SendMessageRequest> requests);
}

