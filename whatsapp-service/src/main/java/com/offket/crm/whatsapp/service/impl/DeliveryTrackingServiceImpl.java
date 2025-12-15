package com.offket.crm.whatsapp.service.impl;

import com.offket.crm.whatsapp.dto.DeliveryStatusUpdateDto;
import com.offket.crm.whatsapp.model.WhatsappMessage;
import com.offket.crm.whatsapp.model.WhatsappMessageDelivery;
import com.offket.crm.whatsapp.repository.WhatsappMessageDeliveryRepository;
import com.offket.crm.whatsapp.repository.WhatsappMessageRepository;
import com.offket.crm.whatsapp.service.DeliveryTrackingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class DeliveryTrackingServiceImpl implements DeliveryTrackingService {

    private static final Logger logger = LoggerFactory.getLogger(DeliveryTrackingServiceImpl.class);

    private final WhatsappMessageDeliveryRepository deliveryRepository;
    private final WhatsappMessageRepository messageRepository;

    public DeliveryTrackingServiceImpl(
            WhatsappMessageDeliveryRepository deliveryRepository,
            WhatsappMessageRepository messageRepository) {
        this.deliveryRepository = deliveryRepository;
        this.messageRepository = messageRepository;
    }

    @Override
    @Transactional
    public void updateDeliveryStatus(DeliveryStatusUpdateDto statusUpdate) {
        logger.info("Updating delivery status for message: {} to {}", 
                statusUpdate.getMessageId(), statusUpdate.getStatus());

        WhatsappMessageDelivery delivery = deliveryRepository.findByMessageId(statusUpdate.getMessageId())
                .orElseGet(() -> {
                    WhatsappMessageDelivery newDelivery = new WhatsappMessageDelivery();
                    newDelivery.setMessageId(statusUpdate.getMessageId());
                    newDelivery.setRecipientPhone(statusUpdate.getRecipientPhone());
                    newDelivery.setTimestamp(statusUpdate.getTimestamp() != null ? 
                            statusUpdate.getTimestamp() : LocalDateTime.now());
                    return newDelivery;
                });

        // Update status
        WhatsappMessageDelivery.DeliveryStatus status = 
                WhatsappMessageDelivery.DeliveryStatus.valueOf(statusUpdate.getStatus().toUpperCase());
        delivery.setStatus(status);

        // Update timestamps
        if (statusUpdate.getDeliveredAt() != null) {
            delivery.setDeliveredAt(statusUpdate.getDeliveredAt());
        }
        if (statusUpdate.getReadAt() != null) {
            delivery.setReadAt(statusUpdate.getReadAt());
        }

        // Update error information if failed
        if (status == WhatsappMessageDelivery.DeliveryStatus.FAILED || 
            status == WhatsappMessageDelivery.DeliveryStatus.REJECTED) {
            delivery.setErrorCode(statusUpdate.getErrorCode());
            delivery.setErrorMessage(statusUpdate.getErrorMessage());
        }

        // Update pricing information
        if (statusUpdate.getPricingModel() != null) {
            delivery.setPricingModel(statusUpdate.getPricingModel());
        }
        if (statusUpdate.getPricingCategory() != null) {
            delivery.setPricingCategory(statusUpdate.getPricingCategory());
        }

        // Update conversation information
        if (statusUpdate.getConversationId() != null) {
            delivery.setConversationId(statusUpdate.getConversationId());
        }
        if (statusUpdate.getConversationOriginType() != null) {
            delivery.setConversationOriginType(statusUpdate.getConversationOriginType());
        }

        deliveryRepository.save(delivery);

        // Update message status
        messageRepository.findByMessageId(statusUpdate.getMessageId()).ifPresent(message -> {
            message.setStatus(statusUpdate.getStatus());
            messageRepository.save(message);
        });

        logger.info("Updated delivery status for message: {}", statusUpdate.getMessageId());
    }

    @Override
    public WhatsappMessageDelivery getDeliveryStatus(String messageId) {
        return deliveryRepository.findByMessageId(messageId)
                .orElseThrow(() -> new RuntimeException("Delivery status not found for message: " + messageId));
    }

    @Override
    @Transactional
    public void trackMessageSent(String messageId, String recipientPhone) {
        DeliveryStatusUpdateDto statusUpdate = new DeliveryStatusUpdateDto();
        statusUpdate.setMessageId(messageId);
        statusUpdate.setRecipientPhone(recipientPhone);
        statusUpdate.setStatus("sent");
        statusUpdate.setTimestamp(LocalDateTime.now());
        updateDeliveryStatus(statusUpdate);
    }

    @Override
    @Transactional
    public void trackMessageDelivered(String messageId, LocalDateTime deliveredAt) {
        DeliveryStatusUpdateDto statusUpdate = new DeliveryStatusUpdateDto();
        statusUpdate.setMessageId(messageId);
        statusUpdate.setStatus("delivered");
        statusUpdate.setDeliveredAt(deliveredAt != null ? deliveredAt : LocalDateTime.now());
        statusUpdate.setTimestamp(LocalDateTime.now());
        updateDeliveryStatus(statusUpdate);
    }

    @Override
    @Transactional
    public void trackMessageRead(String messageId, LocalDateTime readAt) {
        DeliveryStatusUpdateDto statusUpdate = new DeliveryStatusUpdateDto();
        statusUpdate.setMessageId(messageId);
        statusUpdate.setStatus("read");
        statusUpdate.setReadAt(readAt != null ? readAt : LocalDateTime.now());
        statusUpdate.setTimestamp(LocalDateTime.now());
        updateDeliveryStatus(statusUpdate);
    }

    @Override
    @Transactional
    public void trackMessageFailed(String messageId, String errorCode, String errorMessage) {
        DeliveryStatusUpdateDto statusUpdate = new DeliveryStatusUpdateDto();
        statusUpdate.setMessageId(messageId);
        statusUpdate.setStatus("failed");
        statusUpdate.setErrorCode(errorCode);
        statusUpdate.setErrorMessage(errorMessage);
        statusUpdate.setTimestamp(LocalDateTime.now());
        updateDeliveryStatus(statusUpdate);
    }
}

