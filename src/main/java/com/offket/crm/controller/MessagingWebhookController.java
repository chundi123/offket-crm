package com.offket.crm.controller;

import com.offket.crm.model.MessageChannel;
import com.offket.crm.model.MessageStatus;
import com.offket.crm.service.BulkMessagingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Webhook controller for receiving delivery status updates
 * from WhatsApp, Email, and SMS providers
 */
@RestController
@RequestMapping("/api/messaging/webhooks")
@Tag(name = "Messaging Webhooks", description = "Webhook endpoints for delivery status updates")
public class MessagingWebhookController {

    private static final Logger log = LoggerFactory.getLogger(MessagingWebhookController.class);
    
    private final BulkMessagingService bulkMessagingService;
    
    @Value("${whatsapp.webhook-verify-token:}")
    private String whatsappWebhookVerifyToken;
    
    @Autowired
    public MessagingWebhookController(BulkMessagingService bulkMessagingService) {
        this.bulkMessagingService = bulkMessagingService;
    }

    /**
     * WhatsApp webhook for message status updates
     * Handles delivery, read, and failed status updates
     */
    @PostMapping("/whatsapp")
    @Operation(summary = "WhatsApp webhook", description = "Receives delivery status updates from WhatsApp Business API")
    public ResponseEntity<String> whatsappWebhook(@RequestBody Map<String, Object> payload,
                                                   @RequestParam(required = false) String hub_mode,
                                                   @RequestParam(required = false) String hub_verify_token,
                                                   @RequestParam(required = false) String hub_challenge) {
        
        // Webhook verification (GET request)
        if ("subscribe".equals(hub_mode) && whatsappWebhookVerifyToken.equals(hub_verify_token)) {
            log.info("WhatsApp webhook verified");
            return ResponseEntity.ok(hub_challenge);
        }
        
        // Webhook event (POST request)
        try {
            log.info("Received WhatsApp webhook: {}", payload);
            
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> entryList = (List<Map<String, Object>>) payload.get("entry");
            if (entryList != null && !entryList.isEmpty()) {
                for (Map<String, Object> entry : entryList) {
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> changes = (List<Map<String, Object>>) entry.get("changes");
                    if (changes != null) {
                        for (Map<String, Object> change : changes) {
                            Map<String, Object> value = (Map<String, Object>) change.get("value");
                            if (value != null) {
                                @SuppressWarnings("unchecked")
                                List<Map<String, Object>> statuses = (List<Map<String, Object>>) value.get("statuses");
                                if (statuses != null) {
                                    for (Map<String, Object> status : statuses) {
                                        String messageId = (String) status.get("id");
                                        String statusStr = (String) status.get("status");
                                        String recipient = (String) status.get("recipient_id");
                                        
                                        MessageStatus messageStatus = mapWhatsAppStatus(statusStr);
                                        log.info("WhatsApp message status update: {} -> {} for {}", 
                                                messageId, messageStatus, recipient);
                                        
                                        // Update delivery status in database
                                        bulkMessagingService.updateMessageDeliveryStatus(
                                            messageId, messageStatus, null);
                                    }
                                }
                            }
                        }
                    }
                }
            }
            
            return ResponseEntity.ok("OK");
        } catch (Exception e) {
            log.error("Error processing WhatsApp webhook: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error");
        }
    }

    /**
     * Twilio webhook for SMS status updates
     */
    @PostMapping("/twilio/sms")
    @Operation(summary = "Twilio SMS webhook", description = "Receives delivery status updates from Twilio")
    public ResponseEntity<String> twilioSmsWebhook(@RequestParam Map<String, String> params) {
        try {
            String messageSid = params.get("MessageSid");
            String messageStatus = params.get("MessageStatus");
            String errorCode = params.get("ErrorCode");
            
            log.info("Received Twilio SMS webhook: MessageSid={}, Status={}, ErrorCode={}", 
                    messageSid, messageStatus, errorCode);
            
            MessageStatus status = mapTwilioStatus(messageStatus);
            String errorMessage = errorCode != null ? "Twilio error code: " + errorCode : null;
            
            bulkMessagingService.updateMessageDeliveryStatus(messageSid, status, errorMessage);
            
            return ResponseEntity.ok("OK");
        } catch (Exception e) {
            log.error("Error processing Twilio SMS webhook: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error");
        }
    }

    /**
     * Email service webhook (e.g., SendGrid, Mailgun)
     * Generic endpoint that can handle multiple email providers
     */
    @PostMapping("/email")
    @Operation(summary = "Email webhook", description = "Receives delivery status updates from email service providers")
    public ResponseEntity<String> emailWebhook(@RequestBody(required = false) Map<String, Object> payload,
                                               @RequestParam(required = false) Map<String, String> params) {
        try {
            log.info("Received email webhook: payload={}, params={}", payload, params);
            
            // This is a generic endpoint - implement specific logic based on your email provider
            // Common providers: SendGrid, Mailgun, AWS SES, Postmark
            
            String messageId = null;
            String status = null;
            String errorMessage = null;
            
            if (payload != null) {
                // SendGrid format
                if (payload.containsKey("sg_message_id")) {
                    messageId = (String) payload.get("sg_message_id");
                    status = (String) payload.get("event");
                }
                // Mailgun format
                else if (payload.containsKey("message-id")) {
                    messageId = (String) payload.get("message-id");
                    status = (String) payload.get("event");
                }
            }
            
            if (params != null) {
                messageId = params.getOrDefault("message_id", messageId);
                status = params.getOrDefault("event", status);
            }
            
            if (messageId != null && status != null) {
                MessageStatus messageStatus = mapEmailStatus(status);
                bulkMessagingService.updateMessageDeliveryStatus(messageId, messageStatus, errorMessage);
            }
            
            return ResponseEntity.ok("OK");
        } catch (Exception e) {
            log.error("Error processing email webhook: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error");
        }
    }

    // Helper methods

    private MessageStatus mapWhatsAppStatus(String whatsappStatus) {
        if (whatsappStatus == null) return MessageStatus.PENDING;
        
        switch (whatsappStatus.toUpperCase()) {
            case "SENT":
                return MessageStatus.SENT;
            case "DELIVERED":
                return MessageStatus.DELIVERED;
            case "READ":
                return MessageStatus.READ;
            case "FAILED":
                return MessageStatus.FAILED;
            default:
                return MessageStatus.PENDING;
        }
    }

    private MessageStatus mapTwilioStatus(String twilioStatus) {
        if (twilioStatus == null) return MessageStatus.PENDING;
        
        switch (twilioStatus.toUpperCase()) {
            case "QUEUED":
            case "SENDING":
                return MessageStatus.PENDING;
            case "SENT":
                return MessageStatus.SENT;
            case "DELIVERED":
                return MessageStatus.DELIVERED;
            case "UNDELIVERED":
            case "FAILED":
                return MessageStatus.FAILED;
            default:
                return MessageStatus.PENDING;
        }
    }

    private MessageStatus mapEmailStatus(String emailStatus) {
        if (emailStatus == null) return MessageStatus.PENDING;
        
        switch (emailStatus.toUpperCase()) {
            case "SENT":
            case "PROCESSED":
                return MessageStatus.SENT;
            case "DELIVERED":
                return MessageStatus.DELIVERED;
            case "OPENED":
            case "CLICKED":
                return MessageStatus.READ;
            case "BOUNCED":
            case "DROPPED":
            case "DEFERRED":
            case "FAILED":
                return MessageStatus.FAILED;
            default:
                return MessageStatus.PENDING;
        }
    }
}

