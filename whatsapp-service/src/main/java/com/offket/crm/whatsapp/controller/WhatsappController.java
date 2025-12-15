package com.offket.crm.whatsapp.controller;

import com.offket.crm.whatsapp.dto.WhatsappMessageDto;
import com.offket.crm.whatsapp.dto.WhatsappMessageRequestDto;
import com.offket.crm.whatsapp.dto.WhatsappTemplateMessageRequestDto;
import com.offket.crm.whatsapp.service.WhatsappMessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/whatsapp")
@Tag(name = "WhatsApp API", description = "Endpoints for WhatsApp messaging operations")
public class WhatsappController {

    @Autowired
    private WhatsappMessageService whatsappMessageService;

    @PostMapping("/send/text")
    @Operation(summary = "Send a text message via WhatsApp")
    public ResponseEntity<WhatsappMessageDto> sendTextMessage(@RequestBody WhatsappMessageRequestDto requestDto) {
        WhatsappMessageDto response = whatsappMessageService.sendTextMessage(requestDto);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/send/template")
    @Operation(summary = "Send a template message via WhatsApp")
    public ResponseEntity<WhatsappMessageDto> sendTemplateMessage(@RequestBody WhatsappTemplateMessageRequestDto requestDto) {
        WhatsappMessageDto response = whatsappMessageService.sendTemplateMessage(requestDto);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/send/media")
    @Operation(summary = "Send a media message via WhatsApp")
    public ResponseEntity<WhatsappMessageDto> sendMediaMessage(@RequestBody WhatsappMessageRequestDto requestDto) {
        WhatsappMessageDto response = whatsappMessageService.sendMediaMessage(requestDto);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/messages/{id}")
    @Operation(summary = "Get a specific message by ID")
    public ResponseEntity<WhatsappMessageDto> getMessageById(@PathVariable Long id) {
        WhatsappMessageDto response = whatsappMessageService.getMessageById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/messages/chat/{chatSessionId}")
    @Operation(summary = "Get all messages for a chat session")
    public ResponseEntity<List<WhatsappMessageDto>> getMessagesByChatSessionId(@PathVariable Long chatSessionId) {
        List<WhatsappMessageDto> response = whatsappMessageService.getMessagesByChatSessionId(chatSessionId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/messages/{id}/status")
    @Operation(summary = "Update message status")
    public ResponseEntity<Void> updateMessageStatus(@PathVariable Long id, @RequestParam String status) {
        whatsappMessageService.updateMessageStatus(id, status);
        return ResponseEntity.ok().build();
    }
}