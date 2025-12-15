package com.offket.crm.controller;

import com.offket.crm.dto.ai.ChatRequest;
import com.offket.crm.dto.ai.ChatResponse;
import com.offket.crm.service.AIChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai/chat")
@Tag(name = "AI Chat", description = "AI-powered chat assistant for CRM")
public class AIChatController {

    @Autowired
    private AIChatService aiChatService;

    @PostMapping
    @Operation(summary = "Chat with AI assistant", description = "Send a message to the AI assistant and get a response")
    public ResponseEntity<ChatResponse> chat(
            @RequestBody ChatRequest request,
            Authentication authentication) {
        
        // Optionally add user ID from authentication for future use
        if (authentication != null && authentication.isAuthenticated()) {
            @SuppressWarnings("unused")
            String userId = authentication.getName();
            // You can add user context here if needed in the future
        }
        
        ChatResponse response = aiChatService.chat(request);
        return ResponseEntity.ok(response);
    }
}

