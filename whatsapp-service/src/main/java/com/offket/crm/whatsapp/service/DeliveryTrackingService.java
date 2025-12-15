package com.offket.crm.whatsapp.service;

import com.offket.crm.whatsapp.dto.DeliveryStatusUpdateDto;
import com.offket.crm.whatsapp.model.WhatsappMessageDelivery;

import java.time.LocalDateTime;

public interface DeliveryTrackingService {
    void updateDeliveryStatus(DeliveryStatusUpdateDto statusUpdate);
    WhatsappMessageDelivery getDeliveryStatus(String messageId);
    void trackMessageSent(String messageId, String recipientPhone);
    void trackMessageDelivered(String messageId, LocalDateTime deliveredAt);
    void trackMessageRead(String messageId, LocalDateTime readAt);
    void trackMessageFailed(String messageId, String errorCode, String errorMessage);
}

