package com.offket.crm.whatsapp.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.crm.whatsapp.client.WhatsappApiClient;
import com.offket.crm.whatsapp.dto.WhatsappMessageDto;
import com.offket.crm.whatsapp.dto.WhatsappMessageRequestDto;
import com.offket.crm.whatsapp.dto.WhatsappTemplateMessageRequestDto;
import com.offket.crm.whatsapp.kafka.producer.WhatsappEventProducer;
import com.offket.crm.whatsapp.mapper.WhatsappMessageMapper;
import com.offket.crm.whatsapp.model.WhatsappMessage;
import com.offket.crm.whatsapp.repository.WhatsappMessageRepository;
import com.offket.crm.whatsapp.service.WhatsappMessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class WhatsappMessageServiceImplV2 implements WhatsappMessageService {

    private static final Logger logger = LoggerFactory.getLogger(WhatsappMessageServiceImplV2.class);

    @Autowired
    private WhatsappApiClient whatsappApiClient;

    @Autowired
    private WhatsappMessageRepository whatsappMessageRepository;

    @Autowired
    private WhatsappMessageMapper whatsappMessageMapper;

    @Autowired
    private WhatsappEventProducer whatsappEventProducer;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    @Transactional
    public WhatsappMessageDto sendTextMessage(WhatsappMessageRequestDto requestDto) {
        try {
            logger.info("Sending text message to: {}", requestDto.getTo());
            
            // Create message entity
            WhatsappMessage message = createBaseMessage(requestDto, "text");
            message.setContent(requestDto.getText());
            
            // Save to database
            message = whatsappMessageRepository.save(message);
            logger.debug("Saved text message to database with ID: {}", message.getId());

            // Send to WhatsApp API
            String response = whatsappApiClient.sendTextMessage(requestDto);

            // Parse response
            JsonNode responseNode = objectMapper.readTree(response);
            String messageId = extractMessageId(responseNode);
            String status = isSuccessResponse(responseNode) ? "sent" : "failed";

            // Update message with API response
            updateMessageFromApiResponse(message, messageId, status);
            
            // Send event to Kafka
            whatsappEventProducer.sendMessageEvent(whatsappMessageMapper.toDto(message));

            logger.info("Successfully sent text message with ID: {}", message.getId());
            return whatsappMessageMapper.toDto(message);
        } catch (Exception e) {
            logger.error("Error sending text message to {}: {}", requestDto.getTo(), e.getMessage(), e);
            throw new RuntimeException("Failed to send text message", e);
        }
    }

    @Override
    @Transactional
    public WhatsappMessageDto sendTemplateMessage(WhatsappTemplateMessageRequestDto requestDto) {
        try {
            logger.info("Sending template message '{}' to: {}", requestDto.getTemplateName(), requestDto.getTo());
            
            // Create message entity
            WhatsappMessage message = createBaseMessageFromTemplate(requestDto);
            message.setTemplateName(requestDto.getTemplateName());
            message.setTemplateLanguage(requestDto.getTemplateLanguage());
            
            // Save to database
            message = whatsappMessageRepository.save(message);
            logger.debug("Saved template message to database with ID: {}", message.getId());

            // Send to WhatsApp API
            String response = whatsappApiClient.sendTemplateMessage(requestDto);

            // Parse response
            JsonNode responseNode = objectMapper.readTree(response);
            String messageId = extractMessageId(responseNode);
            String status = isSuccessResponse(responseNode) ? "sent" : "failed";

            // Update message with API response
            updateMessageFromApiResponse(message, messageId, status);
            
            // Send event to Kafka
            whatsappEventProducer.sendMessageEvent(whatsappMessageMapper.toDto(message));

            logger.info("Successfully sent template message with ID: {}", message.getId());
            return whatsappMessageMapper.toDto(message);
        } catch (Exception e) {
            logger.error("Error sending template message '{}' to {}: {}", 
                requestDto.getTemplateName(), requestDto.getTo(), e.getMessage(), e);
            throw new RuntimeException("Failed to send template message", e);
        }
    }

    @Override
    @Transactional
    public WhatsappMessageDto sendMediaMessage(WhatsappMessageRequestDto requestDto) {
        try {
            logger.info("Sending {} media message to: {}", requestDto.getType(), requestDto.getTo());
            
            // Create message entity
            WhatsappMessage message = createBaseMessage(requestDto, requestDto.getType());
            message.setMediaUrl(requestDto.getMediaUrl());
            message.setCaption(requestDto.getCaption());
            
            // Save to database
            message = whatsappMessageRepository.save(message);
            logger.debug("Saved media message to database with ID: {}", message.getId());

            // Send to WhatsApp API
            String response = whatsappApiClient.sendMediaMessage(requestDto);

            // Parse response
            JsonNode responseNode = objectMapper.readTree(response);
            String messageId = extractMessageId(responseNode);
            String status = isSuccessResponse(responseNode) ? "sent" : "failed";

            // Update message with API response
            updateMessageFromApiResponse(message, messageId, status);
            
            // Send event to Kafka
            whatsappEventProducer.sendMessageEvent(whatsappMessageMapper.toDto(message));

            logger.info("Successfully sent media message with ID: {}", message.getId());
            return whatsappMessageMapper.toDto(message);
        } catch (Exception e) {
            logger.error("Error sending {} media message to {}: {}", 
                requestDto.getType(), requestDto.getTo(), e.getMessage(), e);
            throw new RuntimeException("Failed to send media message", e);
        }
    }

    @Override
    public List<WhatsappMessageDto> getMessagesByChatSessionId(Long chatSessionId) {
        List<WhatsappMessage> messages = whatsappMessageRepository.findByChatSessionIdOrderByCreatedAtAsc(chatSessionId);
        return whatsappMessageMapper.toDtoList(messages);
    }

    @Override
    public Page<WhatsappMessageDto> getMessagesByChatSessionId(Long chatSessionId, Pageable pageable) {
        Page<WhatsappMessage> messages = whatsappMessageRepository.findByChatSessionIdOrderByCreatedAtAsc(chatSessionId, pageable);
        return messages.map(whatsappMessageMapper::toDto);
    }

    @Override
    public WhatsappMessageDto getMessageById(Long id) {
        WhatsappMessage message = whatsappMessageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Message not found with id: " + id));
        return whatsappMessageMapper.toDto(message);
    }

    @Override
    @Transactional
    public void updateMessageStatus(Long messageId, String status) {
        WhatsappMessage message = whatsappMessageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found with id: " + messageId));
        
        String oldStatus = message.getStatus();
        message.setStatus(status);
        message.setUpdatedAt(LocalDateTime.now());
        whatsappMessageRepository.save(message);
        
        // Send event to Kafka
        whatsappEventProducer.sendMessageEvent(whatsappMessageMapper.toDto(message));
        
        logger.info("Updated message ID {} status from {} to {}", messageId, oldStatus, status);
    }

    @Override
    @Transactional
    public void retrySendMessage(WhatsappMessage message) {
        try {
            logger.info("Retrying message ID: {}", message.getId());
            
            // Increment retry count
            message.setRetryCount(message.getRetryCount() + 1);
            message.setUpdatedAt(LocalDateTime.now());
            
            // Depending on message type, retry appropriately
            switch (message.getMessageType().toLowerCase()) {
                case "text":
                    // For simplicity, we're not reconstructing the original request
                    // In a real implementation, you'd store enough data to recreate the request
                    message.setStatus("retry_failed"); // Placeholder - in reality would attempt resend
                    break;
                case "template":
                    message.setStatus("retry_failed"); // Placeholder - in reality would attempt resend
                    break;
                case "image":
                case "document":
                case "video":
                case "audio":
                    message.setStatus("retry_failed"); // Placeholder - in reality would attempt resend
                    break;
                default:
                    message.setStatus("retry_failed");
                    break;
            }
            
            whatsappMessageRepository.save(message);
            
            // Send event to Kafka
            whatsappEventProducer.sendMessageEvent(whatsappMessageMapper.toDto(message));
            
            logger.info("Retry processed for message ID: {}", message.getId());
        } catch (Exception e) {
            logger.error("Error retrying message ID {}: {}", message.getId(), e.getMessage(), e);
            message.setStatus("retry_failed");
            message.setUpdatedAt(LocalDateTime.now());
            whatsappMessageRepository.save(message);
        }
    }

    private WhatsappMessage createBaseMessage(WhatsappMessageRequestDto requestDto, String messageType) {
        WhatsappMessage message = new WhatsappMessage();
        message.setChatSessionId(requestDto.getChatSessionId());
        message.setFromPhoneNumber(requestDto.getFrom()); // From business
        message.setToPhoneNumber(requestDto.getTo()); // To customer
        message.setFromMe(true);
        message.setMessageType(messageType);
        message.setStatus("pending");
        message.setRetryCount(0);
        message.setTimestamp(String.valueOf(System.currentTimeMillis()));
        message.setCreatedAt(LocalDateTime.now());
        message.setUpdatedAt(LocalDateTime.now());
        return message;
    }

    private WhatsappMessage createBaseMessageFromTemplate(WhatsappTemplateMessageRequestDto requestDto) {
        WhatsappMessage message = new WhatsappMessage();
        message.setChatSessionId(requestDto.getChatSessionId());
        message.setFromPhoneNumber(requestDto.getFrom()); // From business
        message.setToPhoneNumber(requestDto.getTo()); // To customer
        message.setFromMe(true);
        message.setMessageType("template");
        message.setStatus("pending");
        message.setRetryCount(0);
        message.setTimestamp(String.valueOf(System.currentTimeMillis()));
        message.setCreatedAt(LocalDateTime.now());
        message.setUpdatedAt(LocalDateTime.now());
        return message;
    }

    private String extractMessageId(JsonNode responseNode) {
        try {
            return responseNode.path("messages").path(0).path("id").asText();
        } catch (Exception e) {
            logger.warn("Could not extract message ID from response: {}", e.getMessage());
            return null;
        }
    }

    private boolean isSuccessResponse(JsonNode responseNode) {
        try {
            return responseNode.path("success").asBoolean(false);
        } catch (Exception e) {
            logger.warn("Could not determine success status from response: {}", e.getMessage());
            return false;
        }
    }

    private void updateMessageFromApiResponse(WhatsappMessage message, String messageId, String status) {
        message.setMessageId(messageId);
        message.setStatus(status);
        message.setUpdatedAt(LocalDateTime.now());
        whatsappMessageRepository.save(message);
    }
}