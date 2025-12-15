package com.offket.crm.controller;

import com.offket.crm.dto.messaging.BulkMessageRequest;
import com.offket.crm.dto.messaging.BulkMessageResponse;
import com.offket.crm.model.BulkMessageCampaign;
import com.offket.crm.service.BulkMessagingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Bulk Messaging
 * Handles campaigns for WhatsApp, Email, and SMS
 */
@RestController
@RequestMapping("/api/messaging/bulk")
@Tag(name = "Bulk Messaging", description = "Enterprise bulk messaging for WhatsApp, Email, and SMS")
public class BulkMessagingController {

    @Autowired
    private BulkMessagingService bulkMessagingService;

    @PostMapping
    @Operation(summary = "Create bulk message campaign", 
               description = "Create a new campaign to send messages to multiple recipients")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALE', 'SALES')")
    public ResponseEntity<BulkMessageResponse> createCampaign(
            @Valid @RequestBody BulkMessageRequest request) {
        BulkMessageResponse response = bulkMessagingService.createCampaign(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{campaignId}")
    @Operation(summary = "Get campaign status", 
               description = "Get current status and progress of a campaign")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALE', 'SALES')")
    public ResponseEntity<BulkMessageResponse> getCampaignStatus(@PathVariable Long campaignId) {
        BulkMessageResponse response = bulkMessagingService.getCampaignStatus(campaignId);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all campaigns", 
               description = "Get list of all bulk message campaigns")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALE', 'SALES')")
    public ResponseEntity<List<BulkMessageResponse>> getAllCampaigns() {
        List<BulkMessageResponse> campaigns = bulkMessagingService.getAllCampaigns();
        return ResponseEntity.ok(campaigns);
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get campaigns by status", 
               description = "Get campaigns filtered by status (PENDING, PROCESSING, COMPLETED, etc.)")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALE', 'SALES')")
    public ResponseEntity<List<BulkMessageResponse>> getCampaignsByStatus(
            @PathVariable BulkMessageCampaign.CampaignStatus status) {
        List<BulkMessageResponse> campaigns = bulkMessagingService.getCampaignsByStatus(status);
        return ResponseEntity.ok(campaigns);
    }

    @PostMapping("/{campaignId}/start")
    @Operation(summary = "Start campaign", 
               description = "Start processing a pending or paused campaign")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALE', 'SALES')")
    public ResponseEntity<Void> startCampaign(@PathVariable Long campaignId) {
        bulkMessagingService.startCampaign(campaignId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{campaignId}/pause")
    @Operation(summary = "Pause campaign", 
               description = "Pause a running campaign")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALE', 'SALES')")
    public ResponseEntity<Void> pauseCampaign(@PathVariable Long campaignId) {
        bulkMessagingService.pauseCampaign(campaignId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{campaignId}/resume")
    @Operation(summary = "Resume campaign", 
               description = "Resume a paused campaign")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALE', 'SALES')")
    public ResponseEntity<Void> resumeCampaign(@PathVariable Long campaignId) {
        bulkMessagingService.resumeCampaign(campaignId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{campaignId}/cancel")
    @Operation(summary = "Cancel campaign", 
               description = "Cancel a campaign (pending, processing, or paused)")
    @PreAuthorize("hasAnyRole('ADMIN', 'SALE', 'SALES')")
    public ResponseEntity<Void> cancelCampaign(@PathVariable Long campaignId) {
        bulkMessagingService.cancelCampaign(campaignId);
        return ResponseEntity.ok().build();
    }
}

