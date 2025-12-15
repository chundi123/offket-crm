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
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class WhatsappMessageServiceImpl implements WhatsappMessageService {

    private static final Logger logger = LoggerFactory.getLogger(WhatsappMessageServiceImpl.class);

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
    public WhatsappMessageDto sendTextMessage(WhatsappMessageRequestDto requestDto) {
        try {
            // Create message entity
            WhatsappMessage message = new WhatsappMessage();
            message.setChatSessionId(requestDto.getChatSessionId());
            message.setFromMe(true);
            message.setMessageType("text");
            message.setContent(requestDto.getText());
            message.setStatus("PENDING");
            message.setRetryCount(0);
            message.setCreatedAt(LocalDateTime.now());
            message.setUpdatedAt(LocalDateTime.now());

            // Save to database
            message = whatsappMessageRepository.save(message);

            // Send to WhatsApp API
            String response = whatsappApiClient.sendTextMessage(requestDto);

            // Parse response
            JsonNode responseNode = objectMapper.readTree(response);
            String messageId = responseNode.path("messages").path(0).path("id").asText();
            String status = responseNode.path("success").asBoolean() ? "SENT" : "FAILED";

            // Update message with API response
            message.setMessageId(messageId);
            message.setStatus(status);
            message.setUpdatedAt(LocalDateTime.now());
            message = whatsappMessageRepository.save(message);

            // Send event to Kafka
            whatsappEventProducer.sendMessageEvent(whatsappMessageMapper.toDto(message));

            return whatsappMessageMapper.toDto(message);
        } catch (Exception e) {
            logger.error("Error sending text message: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to send text message", e);
        }
    }

    @Override
    public WhatsappMessageDto sendTemplateMessage(WhatsappTemplateMessageRequestDto requestDto) {
        try {
            // Create message entity
            WhatsappMessage message = new WhatsappMessage();
            message.setChatSessionId(requestDto.getChatSessionId());
            message.setFromMe(true);
            message.setMessageType("template");
            message.setContent(requestDto.getTemplateName()); // Store template name
            message.setStatus("PENDING");
            message.setRetryCount(0);
            message.setCreatedAt(LocalDateTime.now());
            message.setUpdatedAt(LocalDateTime.now());

            // Save to database
            message = whatsappMessageRepository.save(message);

            // Send to WhatsApp API
            String response = whatsappApiClient.sendTemplateMessage(requestDto);

            // Parse response
            JsonNode responseNode = objectMapper.readTree(response);
            String messageId = responseNode.path("messages").path(0).path("id").asText();
            String status = responseNode.path("success").asBoolean() ? "SENT" : "FAILED";

            // Update message with API response
            message.setMessageId(messageId);
            message.setStatus(status);
            message.setUpdatedAt(LocalDateTime.now());
            message = whatsappMessageRepository.save(message);

            // Send event to Kafka
            whatsappEventProducer.sendMessageEvent(whatsappMessageMapper.toDto(message));

            return whatsappMessageMapper.toDto(message);
        } catch (Exception e) {
            logger.error("Error sending template message: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to send template message", e);
        }
    }

    @Override
    public WhatsappMessageDto sendMediaMessage(WhatsappMessageRequestDto requestDto) {
        try {
            // Create message entity
            WhatsappMessage message = new WhatsappMessage();
            message.setChatSessionId(requestDto.getChatSessionId());
            message.setFromMe(true);
            message.setMessageType(requestDto.getType()); // image, document, etc.
            message.setContent(requestDto.getCaption()); // Store caption
            message.setStatus("PENDING");
            message.setRetryCount(0);
            message.setCreatedAt(LocalDateTime.now());
            message.setUpdatedAt(LocalDateTime.now());

            // Save to database
            message = whatsappMessageRepository.save(message);

            // Send to WhatsApp API
            String response = whatsappApiClient.sendMediaMessage(requestDto);

            // Parse response
            JsonNode responseNode = objectMapper.readTree(response);
            String messageId = responseNode.path("messages").path(0).path("id").asText();
            String status = responseNode.path("success").asBoolean() ? "SENT" : "FAILED";

            // Update message with API response
            message.setMessageId(messageId);
            message.setStatus(status);
            message.setUpdatedAt(LocalDateTime.now());
            message = whatsappMessageRepository.save(message);

            // Send event to Kafka
            whatsappEventProducer.sendMessageEvent(whatsappMessageMapper.toDto(message));

            return whatsappMessageMapper.toDto(message);
        } catch (Exception e) {
            logger.error("Error sending media message: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to send media message", e);
        }
    }

    @Override
    public List<WhatsappMessageDto> getMessagesByChatSessionId(Long chatSessionId) {
        List<WhatsappMessage> messages = whatsappMessageRepository.findByChatSessionId(chatSessionId);
        return whatsappMessageMapper.toDtoList(messages);
    }

    @Override
    public Page<WhatsappMessageDto> getMessagesByChatSessionId(Long chatSessionId, Pageable pageable) {
        return whatsappMessageRepository.findByChatSessionIdOrderByCreatedAtAsc(chatSessionId, pageable)
                .map(whatsappMessageMapper::toDto);
    }

    @Override
    public WhatsappMessageDto getMessageById(Long id) {
        WhatsappMessage message = whatsappMessageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Message not found with id: " + id));
        return whatsappMessageMapper.toDto(message);
    }

    @Override
    public void updateMessageStatus(Long messageId, String status) {
        WhatsappMessage message = whatsappMessageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found with id: " + messageId));
        
        message.setStatus(status);
        message.setUpdatedAt(LocalDateTime.now());
        whatsappMessageRepository.save(message);
        
        // Send event to Kafka
        whatsappEventProducer.sendMessageEvent(whatsappMessageMapper.toDto(message));
    }

    @Override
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
                    message.setStatus("RETRY_FAILED"); // Placeholder - in reality would attempt resend
                    break;
                case "template":
                    message.setStatus("RETRY_FAILED"); // Placeholder - in reality would attempt resend
                    break;
                case "image":
                case "document":
                case "video":
                case "audio":
                    message.setStatus("RETRY_FAILED"); // Placeholder - in reality would attempt resend
                    break;
                default:
                    message.setStatus("RETRY_FAILED");
                    break;
            }
            
            whatsappMessageRepository.save(message);
            
            // Send event to Kafka
            whatsappEventProducer.sendMessageEvent(whatsappMessageMapper.toDto(message));
            
            logger.info("Retry processed for message ID: {}", message.getId());
        } catch (Exception e) {
            logger.error("Error retrying message ID {}: {}", message.getId(), e.getMessage(), e);
            message.setStatus("RETRY_FAILED");
            message.setUpdatedAt(LocalDateTime.now());
            whatsappMessageRepository.save(message);
        }
    }
}