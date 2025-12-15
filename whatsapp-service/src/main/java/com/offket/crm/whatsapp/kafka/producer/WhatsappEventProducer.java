package com.offket.crm.whatsapp.kafka.producer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.crm.whatsapp.dto.WhatsappMessageDto;
import com.offket.crm.whatsapp.dto.WhatsappWebhookDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class WhatsappEventProducer {

    private static final Logger logger = LoggerFactory.getLogger(WhatsappEventProducer.class);
    private static final String WHATSAPP_MESSAGE_TOPIC = "whatsapp.messages";
    private static final String WHATSAPP_WEBHOOK_TOPIC = "whatsapp.webhooks";
    private static final String WHATSAPP_STATUS_UPDATE_TOPIC = "whatsapp.status.updates";

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    public void sendMessageEvent(WhatsappMessageDto messageDto) {
        try {
            String messageJson = objectMapper.writeValueAsString(messageDto);
            kafkaTemplate.send(WHATSAPP_MESSAGE_TOPIC, messageDto.getId().toString(), messageJson);
            logger.info("Sent WhatsApp message event: {}", messageDto.getId());
        } catch (JsonProcessingException e) {
            logger.error("Error serializing WhatsApp message: {}", e.getMessage(), e);
        }
    }

    public void sendWebhookEvent(WhatsappWebhookDto webhookDto) {
        try {
            String webhookJson = objectMapper.writeValueAsString(webhookDto);
            kafkaTemplate.send(WHATSAPP_WEBHOOK_TOPIC, webhookDto.getId().toString(), webhookJson);
            logger.info("Sent WhatsApp webhook event: {}", webhookDto.getId());
        } catch (JsonProcessingException e) {
            logger.error("Error serializing WhatsApp webhook: {}", e.getMessage(), e);
        }
    }

    public void sendStatusUpdateEvent(Long messageId, String status) {
        try {
            String statusUpdateJson = objectMapper.writeValueAsString(
                new StatusUpdate(messageId, status));
            kafkaTemplate.send(WHATSAPP_STATUS_UPDATE_TOPIC, messageId.toString(), statusUpdateJson);
            logger.info("Sent WhatsApp status update event for message ID {}: {}", messageId, status);
        } catch (JsonProcessingException e) {
            logger.error("Error serializing WhatsApp status update: {}", e.getMessage(), e);
        }
    }

    private static class StatusUpdate {
        private Long messageId;
        private String status;

        public StatusUpdate(Long messageId, String status) {
            this.messageId = messageId;
            this.status = status;
        }

        public Long getMessageId() {
            return messageId;
        }

        public String getStatus() {
            return status;
        }
    }
}