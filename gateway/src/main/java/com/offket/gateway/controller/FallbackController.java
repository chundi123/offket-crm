package com.offket.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * PRODUCTION-READY Circuit Breaker Fallback Controller
 * 
 * CRITICAL FIX: Provides graceful degradation when services are unavailable
 * Returns user-friendly error messages instead of raw errors
 */
@RestController
public class FallbackController {
    
    @RequestMapping("/fallback/crm")
    public ResponseEntity<Map<String, Object>> crmFallback() {
        return createFallbackResponse("CRM service is temporarily unavailable. Please try again later.");
    }
    
    @RequestMapping("/fallback/auth")
    public ResponseEntity<Map<String, Object>> authFallback() {
        return createFallbackResponse("Authentication service is temporarily unavailable. Please try again later.");
    }
    
    @RequestMapping("/fallback/lead")
    public ResponseEntity<Map<String, Object>> leadFallback() {
        return createFallbackResponse("Lead service is temporarily unavailable. Please try again later.");
    }
    
    @RequestMapping("/fallback/deal")
    public ResponseEntity<Map<String, Object>> dealFallback() {
        return createFallbackResponse("Deal service is temporarily unavailable. Please try again later.");
    }
    
    @RequestMapping("/fallback/contact")
    public ResponseEntity<Map<String, Object>> contactFallback() {
        return createFallbackResponse("Contact service is temporarily unavailable. Please try again later.");
    }
    
    @RequestMapping("/fallback/task")
    public ResponseEntity<Map<String, Object>> taskFallback() {
        return createFallbackResponse("Task service is temporarily unavailable. Please try again later.");
    }
    
    @RequestMapping("/fallback/ticket")
    public ResponseEntity<Map<String, Object>> ticketFallback() {
        return createFallbackResponse("Ticket service is temporarily unavailable. Please try again later.");
    }
    
    @RequestMapping("/fallback/notification")
    public ResponseEntity<Map<String, Object>> notificationFallback() {
        return createFallbackResponse("Notification service is temporarily unavailable. Please try again later.");
    }
    
    @RequestMapping("/fallback/report")
    public ResponseEntity<Map<String, Object>> reportFallback() {
        return createFallbackResponse("Report service is temporarily unavailable. Please try again later.");
    }
    
    @RequestMapping("/fallback/audit")
    public ResponseEntity<Map<String, Object>> auditFallback() {
        return createFallbackResponse("Audit service is temporarily unavailable. Please try again later.");
    }
    
    @RequestMapping("/fallback/ai")
    public ResponseEntity<Map<String, Object>> aiFallback() {
        return createFallbackResponse("AI service is temporarily unavailable. Please try again later.");
    }
    
    @RequestMapping("/fallback/whatsapp")
    public ResponseEntity<Map<String, Object>> whatsappFallback() {
        return createFallbackResponse("WhatsApp service is temporarily unavailable. Please try again later.");
    }
    
    @RequestMapping("/fallback/user")
    public ResponseEntity<Map<String, Object>> userFallback() {
        return createFallbackResponse("User service is temporarily unavailable. Please try again later.");
    }
    
    private ResponseEntity<Map<String, Object>> createFallbackResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("error", "Service Unavailable");
        response.put("message", message);
        response.put("timestamp", LocalDateTime.now().toString());
        response.put("status", HttpStatus.SERVICE_UNAVAILABLE.value());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
    }
}
