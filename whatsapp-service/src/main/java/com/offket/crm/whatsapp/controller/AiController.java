package com.offket.crm.whatsapp.controller;

import com.offket.crm.whatsapp.ai.AiService;
import com.offket.crm.whatsapp.dto.AiSmartReplyRequestDto;
import com.offket.crm.whatsapp.dto.AiSmartReplyResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/whatsapp/ai")
@Tag(name = "WhatsApp AI Features", description = "AI-powered features for WhatsApp messaging")
public class AiController {

    @Autowired
    private AiService aiService;

    @PostMapping("/smart-reply")
    @Operation(summary = "Generate smart replies for a WhatsApp message")
    public ResponseEntity<AiSmartReplyResponseDto> generateSmartReply(@RequestBody AiSmartReplyRequestDto requestDto) {
        AiSmartReplyResponseDto response = aiService.generateSmartReply(requestDto);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/tag-message")
    @Operation(summary = "Auto-tag a WhatsApp message")
    public ResponseEntity<String> autoTagMessage(@RequestParam String messageContent) {
        String tag = aiService.autoTagMessage(messageContent);
        return ResponseEntity.ok(tag);
    }

    @PostMapping("/qualify-lead")
    @Operation(summary = "Qualify a lead based on WhatsApp chat content")
    public ResponseEntity<Double> qualifyLeadFromChat(@RequestParam String chatContent) {
        double score = aiService.qualifyLeadFromChat(chatContent);
        return ResponseEntity.ok(score);
    }

    @PostMapping("/analyze-sentiment")
    @Operation(summary = "Analyze sentiment of a WhatsApp message")
    public ResponseEntity<String> analyzeSentiment(@RequestParam String messageContent) {
        String sentiment = aiService.analyzeSentiment(messageContent);
        return ResponseEntity.ok(sentiment);
    }

    @PostMapping("/summarize-chat")
    @Operation(summary = "Generate summary of a WhatsApp chat")
    public ResponseEntity<String> generateChatSummary(@RequestParam String chatContent) {
        String summary = aiService.generateChatSummary(chatContent);
        return ResponseEntity.ok(summary);
    }
}