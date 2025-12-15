package com.offket.crm.whatsapp.controller;

import com.offket.crm.whatsapp.dto.BulkMessageRequestDto;
import com.offket.crm.whatsapp.dto.BulkMessageResponseDto;
import com.offket.crm.whatsapp.service.BulkMessagingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/whatsapp/bulk")
@Tag(name = "WhatsApp Bulk Messaging", description = "Endpoints for bulk messaging operations")
public class BulkMessagingController {

    private final BulkMessagingService bulkMessagingService;

    public BulkMessagingController(BulkMessagingService bulkMessagingService) {
        this.bulkMessagingService = bulkMessagingService;
    }

    @PostMapping
    @Operation(summary = "Create a bulk message campaign")
    public ResponseEntity<BulkMessageResponseDto> createBulkMessage(@Valid @RequestBody BulkMessageRequestDto request) {
        BulkMessageResponseDto response = bulkMessagingService.createBulkMessage(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get bulk message status")
    public ResponseEntity<BulkMessageResponseDto> getBulkMessageStatus(@PathVariable Long id) {
        BulkMessageResponseDto response = bulkMessagingService.getBulkMessageStatus(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/process")
    @Operation(summary = "Process a bulk message campaign")
    public ResponseEntity<Void> processBulkMessage(@PathVariable Long id) {
        bulkMessagingService.processBulkMessage(id);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel a bulk message campaign")
    public ResponseEntity<Void> cancelBulkMessage(@PathVariable Long id) {
        bulkMessagingService.cancelBulkMessage(id);
        return ResponseEntity.ok().build();
    }
}

