package com.offket.crm.controller;

import com.offket.crm.service.PhonePeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * PhonePe Webhook Controller
 * Receives payment notifications from PhonePe
 */
@RestController
@RequestMapping("/api/webhooks/phonepe")
@CrossOrigin(origins = {"${frontend.url:http://localhost:3000}", "http://localhost:3000", "http://localhost:5173", "http://127.0.0.1:3000", "http://127.0.0.1:5173"}, allowCredentials = "true")
public class PhonePeWebhookController {
    
    private static final Logger logger = LoggerFactory.getLogger(PhonePeWebhookController.class);
    
    private final PhonePeService phonePeService;
    
    public PhonePeWebhookController(PhonePeService phonePeService) {
        this.phonePeService = phonePeService;
    }
    
    /**
     * Handle PhonePe payment webhook
     * This endpoint receives payment status updates from PhonePe
     */
    @PostMapping("/payment")
    public ResponseEntity<Map<String, Object>> handlePaymentWebhook(@RequestBody Map<String, Object> webhookData) {
        try {
            logger.info("Received PhonePe webhook: {}", webhookData);
            
            // Process webhook
            PhonePeService.PaymentVerificationResult result = phonePeService.processWebhook(webhookData);
            
            Map<String, Object> response = new HashMap<>();
            if (result.isSuccess()) {
                response.put("success", true);
                response.put("message", result.getMessage());
                response.put("transactionId", result.getTransactionId());
                response.put("phonepeTransactionId", result.getPhonepeTransactionId());
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", result.getMessage());
                response.put("transactionId", result.getTransactionId());
                return ResponseEntity.badRequest().body(response);
            }
            
        } catch (Exception e) {
            logger.error("Error processing PhonePe webhook: {}", e.getMessage(), e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error processing webhook: " + e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }
    
    /**
     * Health check endpoint for webhook
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "ok");
        response.put("service", "PhonePe Webhook");
        return ResponseEntity.ok(response);
    }
}

