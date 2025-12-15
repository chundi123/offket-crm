package com.offket.crm.whatsapp.webhook;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.crm.whatsapp.dto.DeliveryStatusUpdateDto;
import com.offket.crm.whatsapp.dto.WhatsappMessageDto;
import com.offket.crm.whatsapp.dto.WhatsappMessageRequestDto;
import com.offket.crm.whatsapp.service.AIAutoReplyService;
import com.offket.crm.whatsapp.service.DeliveryTrackingService;
import com.offket.crm.whatsapp.service.WhatsappMessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@RestController
@RequestMapping("/api/whatsapp/webhook")
public class EnhancedWebhookController {

    private static final Logger logger = LoggerFactory.getLogger(EnhancedWebhookController.class);

    @Value("${whatsapp.webhook.verify-token:default_verify_token_12345}")
    private String verifyToken;

    private final ObjectMapper objectMapper;
    private final DeliveryTrackingService deliveryTrackingService;
    private final AIAutoReplyService aiAutoReplyService;
    private final WhatsappMessageService whatsappMessageService;

    public EnhancedWebhookController(
            ObjectMapper objectMapper,
            DeliveryTrackingService deliveryTrackingService,
            AIAutoReplyService aiAutoReplyService,
            WhatsappMessageService whatsappMessageService) {
        this.objectMapper = objectMapper;
        this.deliveryTrackingService = deliveryTrackingService;
        this.aiAutoReplyService = aiAutoReplyService;
        this.whatsappMessageService = whatsappMessageService;
    }

    @GetMapping
    public ResponseEntity<String> verifyWebhook(
            @RequestParam("hub.mode") String mode,
            @RequestParam("hub.verify_token") String token,
            @RequestParam("hub.challenge") String challenge) {
        
        logger.info("Webhook verification request: mode={}, token={}", mode, token);
        
        if ("subscribe".equals(mode) && verifyToken.equals(token)) {
            logger.info("Webhook verified successfully");
            return ResponseEntity.ok(challenge);
        } else {
            logger.warn("Webhook verification failed");
            return ResponseEntity.status(403).body("Forbidden");
        }
    }

    @PostMapping
    public ResponseEntity<String> handleWebhook(@RequestBody String payload) {
        try {
            logger.info("Received webhook payload: {}", payload);
            JsonNode rootNode = objectMapper.readTree(payload);

            if (rootNode.has("object") && "whatsapp_business_account".equals(rootNode.get("object").asText())) {
                JsonNode entryArray = rootNode.get("entry");
                if (entryArray != null && entryArray.isArray()) {
                    for (JsonNode entry : entryArray) {
                        JsonNode changes = entry.get("changes");
                        if (changes != null && changes.isArray()) {
                            for (JsonNode change : changes) {
                                JsonNode value = change.get("value");
                                if (value != null) {
                                    handleWebhookValue(value);
                                }
                            }
                        }
                    }
                }
            }

            return ResponseEntity.ok("OK");
        } catch (Exception e) {
            logger.error("Error processing webhook: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body("Error processing webhook");
        }
    }

    private void handleWebhookValue(JsonNode value) {
        // Handle status updates (delivery, read, etc.)
        if (value.has("statuses")) {
            handleStatusUpdates(value.get("statuses"));
        }

        // Handle incoming messages
        if (value.has("messages")) {
            handleIncomingMessages(value.get("messages"));
        }
    }

    private void handleStatusUpdates(JsonNode statuses) {
        for (JsonNode status : statuses) {
            String messageId = status.get("id").asText();
            String statusValue = status.get("status").asText();
            String recipientPhone = status.get("recipient_id").asText();

            DeliveryStatusUpdateDto statusUpdate = new DeliveryStatusUpdateDto();
            statusUpdate.setMessageId(messageId);
            statusUpdate.setRecipientPhone(recipientPhone);
            statusUpdate.setStatus(statusValue);

            // Parse timestamp
            if (status.has("timestamp")) {
                long timestamp = status.get("timestamp").asLong();
                statusUpdate.setTimestamp(LocalDateTime.ofInstant(
                        Instant.ofEpochSecond(timestamp), ZoneId.systemDefault()));
            }

            // Handle specific statuses
            switch (statusValue) {
                case "delivered":
                    statusUpdate.setDeliveredAt(statusUpdate.getTimestamp());
                    deliveryTrackingService.trackMessageDelivered(messageId, statusUpdate.getDeliveredAt());
                    break;
                case "read":
                    statusUpdate.setReadAt(statusUpdate.getTimestamp());
                    deliveryTrackingService.trackMessageRead(messageId, statusUpdate.getReadAt());
                    break;
                case "failed":
                    if (status.has("errors")) {
                        JsonNode errors = status.get("errors");
                        if (errors.isArray() && errors.size() > 0) {
                            JsonNode error = errors.get(0);
                            statusUpdate.setErrorCode(error.get("code").asText());
                            statusUpdate.setErrorMessage(error.get("title").asText());
                        }
                    }
                    deliveryTrackingService.trackMessageFailed(
                            messageId, statusUpdate.getErrorCode(), statusUpdate.getErrorMessage());
                    break;
                case "sent":
                    deliveryTrackingService.trackMessageSent(messageId, recipientPhone);
                    break;
            }

            deliveryTrackingService.updateDeliveryStatus(statusUpdate);
        }
    }

    private void handleIncomingMessages(JsonNode messages) {
        for (JsonNode message : messages) {
            try {
                String messageId = message.get("id").asText();
                String from = message.get("from").asText();
                String timestamp = message.get("timestamp").asText();

                // Extract message content
                String text = null;
                if (message.has("text")) {
                    text = message.get("text").get("body").asText();
                }

                // Create message DTO for processing
                WhatsappMessageDto messageDto = new WhatsappMessageDto();
                messageDto.setMessageId(messageId);
                messageDto.setFromPhoneNumber(from);
                messageDto.setContent(text);
                messageDto.setFromMe(false);
                messageDto.setTimestamp(timestamp);

                logger.info("Received incoming message from {}: {}", from, text);

                // Check if auto-reply should be sent
                if (aiAutoReplyService.shouldAutoReply(messageDto)) {
                    WhatsappMessageRequestDto autoReply = aiAutoReplyService.generateAutoReply(messageDto);
                    whatsappMessageService.sendTextMessage(autoReply);
                    logger.info("Sent auto-reply to: {}", from);
                }

            } catch (Exception e) {
                logger.error("Error processing incoming message: {}", e.getMessage(), e);
            }
        }
    }
}

