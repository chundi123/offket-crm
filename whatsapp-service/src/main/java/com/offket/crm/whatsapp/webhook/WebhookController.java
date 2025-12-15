package com.offket.crm.whatsapp.webhook;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.crm.whatsapp.dto.WhatsappWebhookDto;
import com.offket.crm.whatsapp.kafka.producer.WhatsappEventProducer;
import com.offket.crm.whatsapp.model.WhatsappWebhook;
import com.offket.crm.whatsapp.repository.WhatsappWebhookRepository;
import com.offket.crm.whatsapp.service.WhatsappWebhookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/webhook/whatsapp")
@Tag(name = "WhatsApp Webhook", description = "Endpoint for receiving WhatsApp webhook events")
public class WebhookController {

    private static final Logger logger = LoggerFactory.getLogger(WebhookController.class);

    @Value("${whatsapp.webhook.verify-token}")
    private String verifyToken;

    @Autowired
    private WhatsappWebhookRepository whatsappWebhookRepository;

    @Autowired
    private WhatsappWebhookService whatsappWebhookService;

    @Autowired
    private WhatsappEventProducer whatsappEventProducer;

    @Autowired
    private ObjectMapper objectMapper;

    @GetMapping
    @Operation(summary = "Verify webhook subscription")
    public ResponseEntity<String> verifyWebhook(
            @RequestParam("hub.mode") String mode,
            @RequestParam("hub.verify_token") String token,
            @RequestParam("hub.challenge") String challenge) {

        logger.info("Webhook verification request received: mode={}, token={}", mode, token);

        // Check if a token and mode is in the query string
        if ("subscribe".equals(mode) && token!= null && token.equals(verifyToken)) {
            logger.info("Webhook verified successfully");
            // Responds with the challenge parameter
            return ResponseEntity.ok(challenge);
        } else {
            logger.warn("Webhook verification failed: Invalid token or mode");
            // Responds with '403 Forbidden' if verify tokens do not match
            return ResponseEntity.status(403).body("Verification failed");
        }
    }

    @PostMapping
    @Operation(summary = "Handle incoming webhook events")
    public ResponseEntity<String> handleWebhook(@RequestBody String payload) {
        try {
            logger.info("Webhook event received: {}", payload);

            // Save raw webhook data
            WhatsappWebhook webhook = new WhatsappWebhook();
            webhook.setPayload(payload);
            webhook.setReceivedAt(LocalDateTime.now());
            webhook = whatsappWebhookRepository.save(webhook);

            // Send event to Kafka
            WhatsappWebhookDto webhookDto = new WhatsappWebhookDto();
            webhookDto.setId(webhook.getId());
            webhookDto.setPayload(payload);
            whatsappEventProducer.sendWebhookEvent(webhookDto);

            // Parse the webhook payload
            JsonNode rootNode = objectMapper.readTree(payload);
            
            // Process each entry in the webhook
            JsonNode entryArray = rootNode.path("entry");
            if (entryArray.isArray()) {
                for (JsonNode entryNode : entryArray) {
                    processEntry(entryNode);
                }
            }

            return ResponseEntity.ok("EVENT_RECEIVED");
        } catch (Exception e) {
            logger.error("Error processing webhook: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body("Error processing webhook");
        }
    }

    private void processEntry(JsonNode entryNode) {
        try {
            String phoneNumberId = entryNode.path("changes").path(0).path("value").path("metadata").path("phone_number_id").asText();
            
            // Get changes array
            JsonNode changesArray = entryNode.path("changes");
            if (changesArray.isArray()) {
                for (JsonNode changeNode : changesArray) {
                    JsonNode valueNode = changeNode.path("value");
                    
                    // Process messages
                    JsonNode messagesArray = valueNode.path("messages");
                    if (messagesArray.isArray()) {
                        for (JsonNode messageNode : messagesArray) {
                            whatsappWebhookService.processIncomingMessage(messageNode, phoneNumberId);
                        }
                    }
                    
                    // Process message status updates
                    JsonNode statusesArray = valueNode.path("statuses");
                    if (statusesArray.isArray()) {
                        for (JsonNode statusNode : statusesArray) {
                            whatsappWebhookService.processStatusUpdate(statusNode);
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Error processing entry: {}", e.getMessage(), e);
        }
    }
}