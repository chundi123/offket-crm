package com.offket.crm.service;

import com.offket.crm.dto.messaging.SendMessageRequest;
import com.offket.crm.dto.messaging.SendMessageResponse;

/**
 * SMS-specific messaging service
 */
public interface SMSMessagingService extends MessagingService {
    SendMessageResponse sendSMS(SendMessageRequest request);
    SendMessageResponse sendBulkSMS(java.util.List<SendMessageRequest> requests);
}

