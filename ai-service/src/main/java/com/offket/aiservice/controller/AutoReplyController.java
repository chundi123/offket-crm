package com.offket.aiservice.controller;

import com.offket.aiservice.dto.AutoReplyRequest;
import com.offket.aiservice.dto.AutoReplyResponse;
import com.offket.aiservice.service.AutoReplyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Auto Reply", description = "AI-powered auto-reply generation APIs")
@RestController
@RequestMapping("/api/ai/auto-reply")
@RequiredArgsConstructor
public class AutoReplyController {

    private final AutoReplyService autoReplyService;

    @Operation(summary = "Generate auto-reply")
    @PostMapping
    public ResponseEntity<AutoReplyResponse> generateAutoReply(@RequestBody AutoReplyRequest request) {
        AutoReplyResponse response = autoReplyService.generateAutoReply(request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Approve auto-reply")
    @PostMapping("/{id}/approve")
    public ResponseEntity<AutoReplyResponse> approveAutoReply(@PathVariable Long id) {
        AutoReplyResponse response = autoReplyService.approveAutoReply(id);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Reject auto-reply")
    @PostMapping("/{id}/reject")
    public ResponseEntity<AutoReplyResponse> rejectAutoReply(@PathVariable Long id) {
        AutoReplyResponse response = autoReplyService.rejectAutoReply(id);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get auto-replies for ticket")
    @GetMapping("/ticket/{ticketId}")
    public ResponseEntity<List<AutoReplyResponse>> getAutoRepliesForTicket(@PathVariable Long ticketId) {
        List<AutoReplyResponse> responses = autoReplyService.getAutoRepliesForTicket(ticketId);
        return ResponseEntity.ok(responses);
    }
}

