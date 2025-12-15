package com.offket.crm.whatsapp.controller;

import com.offket.crm.whatsapp.dto.WhatsappBroadcastDto;
import com.offket.crm.whatsapp.dto.WhatsappBroadcastRequestDto;
import com.offket.crm.whatsapp.service.WhatsappBroadcastService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/whatsapp/broadcasts")
@Tag(name = "WhatsApp Broadcast API", description = "Endpoints for WhatsApp broadcast operations")
public class WhatsappBroadcastController {

    @Autowired
    private WhatsappBroadcastService whatsappBroadcastService;

    @PostMapping
    @Operation(summary = "Create a new WhatsApp broadcast")
    public ResponseEntity<WhatsappBroadcastDto> createBroadcast(@RequestBody WhatsappBroadcastRequestDto requestDto) {
        WhatsappBroadcastDto response = whatsappBroadcastService.createBroadcast(requestDto);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a specific broadcast by ID")
    public ResponseEntity<WhatsappBroadcastDto> getBroadcastById(@PathVariable Long id) {
        WhatsappBroadcastDto response = whatsappBroadcastService.getBroadcastById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get broadcasts for an account")
    public ResponseEntity<Page<WhatsappBroadcastDto>> getBroadcastsByAccount(
            @RequestParam Long accountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<WhatsappBroadcastDto> response = whatsappBroadcastService.getBroadcastsByAccount(accountId, pageable);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a WhatsApp broadcast")
    public ResponseEntity<WhatsappBroadcastDto> updateBroadcast(
            @PathVariable Long id, 
            @RequestBody WhatsappBroadcastRequestDto requestDto) {
        WhatsappBroadcastDto response = whatsappBroadcastService.updateBroadcast(id, requestDto);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a WhatsApp broadcast")
    public ResponseEntity<Void> deleteBroadcast(@PathVariable Long id) {
        whatsappBroadcastService.deleteBroadcast(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/schedule")
    @Operation(summary = "Schedule a WhatsApp broadcast")
    public ResponseEntity<Void> scheduleBroadcast(@PathVariable Long id) {
        whatsappBroadcastService.scheduleBroadcast(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel a scheduled WhatsApp broadcast")
    public ResponseEntity<Void> cancelBroadcast(@PathVariable Long id) {
        whatsappBroadcastService.cancelBroadcast(id);
        return ResponseEntity.ok().build();
    }
}