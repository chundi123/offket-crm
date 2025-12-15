package com.offket.crm.whatsapp.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.offket.crm.whatsapp.kafka.producer.WhatsappEventProducer;
import com.offket.crm.whatsapp.mapper.WhatsappMessageMapper;
import com.offket.crm.whatsapp.model.WhatsappMessage;
import com.offket.crm.whatsapp.repository.WhatsappMessageRepository;
import com.offket.crm.whatsapp.service.WhatsappChatSessionService;
import com.offket.crm.whatsapp.service.WhatsappWebhookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class WhatsappWebhookServiceImpl implements WhatsappWebhookService {

    private static final Logger logger = LoggerFactory.getLogger(WhatsappWebhookServiceImpl.class);

    @Autowired
    private WhatsappChatSessionService whatsappChatSessionService;

    @Autowired
    private WhatsappMessageRepository whatsappMessageRepository;

    @Autowired
    private WhatsappMessageMapper whatsappMessageMapper;

    @Autowired
    private WhatsappEventProducer whatsappEventProducer;

    @Override
    public void processIncomingMessage(JsonNode messageNode, String phoneNumberId) {
        try {
            String messageId = messageNode.path("id").asText();
            String from = messageNode.path("from").asText();
            String type = messageNode.path("type").asText();
            String timestamp = messageNode.path("timestamp").asText();

            logger.info("Processing incoming {} message from {} with ID {}", type, from, messageId);

            // Ensure chat session exists
            Long chatSessionId = whatsappChatSessionService.ensureChatSessionExists(from, phoneNumberId);

            // Create message entity
            WhatsappMessage message = new WhatsappMessage();
            message.setChatSessionId(chatSessionId);
            message.setMessageId(messageId);
            message.setFromPhoneNumber(from);
            message.setFromMe(false); // It's an incoming message
            message.setMessageType(type);
            message.setTimestamp(timestamp);
            message.setStatus("DELIVERED"); // Since we received it, it was delivered
            message.setCreatedAt(LocalDateTime.now());
            message.setUpdatedAt(LocalDateTime.now());

            // Extract content based on message type
            String content = extractContentFromMessage(messageNode, type);
            message.setContent(content);

            // Save message to database
            message = whatsappMessageRepository.save(message);

            // Send event to Kafka
            whatsappEventProducer.sendMessageEvent(whatsappMessageMapper.toDto(message));

            logger.info("Saved incoming message from {}: {}", from, content);
        } catch (Exception e) {
            logger.error("Error processing incoming message: {}", e.getMessage(), e);
        }
    }

    @Override
    public void processStatusUpdate(JsonNode statusNode) {
        try {
            String messageId = statusNode.path("id").asText();
            String status = statusNode.path("status").asText();
            String timestamp = statusNode.path("timestamp").asText();

            logger.info("Processing status update for message ID {}: {}", messageId, status);

            // Note: The messageId here is the WhatsApp message ID, not our internal ID
            // In a production system, we would need to map between WhatsApp IDs and our internal IDs
            // For now, we'll just log the status update

            // Send status update event to Kafka
            whatsappEventProducer.sendStatusUpdateEvent(null, status);

            logger.info("Processed status update for message ID {}: {}", messageId, status);
        } catch (Exception e) {
            logger.error("Error processing status update: {}", e.getMessage(), e);
        }
    }

    private String extractContentFromMessage(JsonNode messageNode, String type) {
        String content = "";

        switch (type) {
            case "text":
                content = messageNode.path("text").path("body").asText();
                break;
            case "image":
                content = "[Image]";
                if (messageNode.path("image").has("caption")) {
                    content += ": " + messageNode.path("image").path("caption").asText();
                }
                break;
            case "document":
                content = "[Document]";
                if (messageNode.path("document").has("caption")) {
                    content += ": " + messageNode.path("document").path("caption").asText();
                }
                break;
            case "audio":
                content = "[Audio]";
                break;
            case "video":
                content = "[Video]";
                if (messageNode.path("video").has("caption")) {
                    content += ": " + messageNode.path("video").path("caption").asText();
                }
                break;
            case "sticker":
                content = "[Sticker]";
                break;
            case "location":
                content = "[Location]";
                break;
            case "contacts":
                content = "[Contact]";
                break;
            case "button":
                content = messageNode.path("button").path("text").asText();
                break;
            case "interactive":
                content = "[Interactive Message]";
                break;
            default:
                content = "[Unsupported Message Type: " + type + "]";
                break;
        }

        return content;
    }
}