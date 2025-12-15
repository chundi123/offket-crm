package com.offket.contactservice.controller;

import com.offket.contactservice.dto.ContactInteractionRequest;
import com.offket.contactservice.dto.ContactInteractionResponse;
import com.offket.contactservice.model.InteractionType;
import com.offket.contactservice.service.ContactInteractionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/contacts/{contactId}/interactions")
@RequiredArgsConstructor
public class ContactInteractionController {

    private final ContactInteractionService interactionService;

    @PostMapping
    public ResponseEntity<ContactInteractionResponse> create(
            @PathVariable Long contactId,
            @Valid @RequestBody ContactInteractionRequest request) {
        // Ensure contactId in request matches path variable
        request.setContactId(contactId);
        return ResponseEntity.status(201).body(interactionService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContactInteractionResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(interactionService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<ContactInteractionResponse>> getByContactId(
            @PathVariable Long contactId,
            @RequestParam(required = false) InteractionType type,
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        if (type != null) {
            return ResponseEntity.ok(interactionService.getByContactIdAndType(contactId, type));
        }
        
        if (startDate != null && endDate != null) {
            return ResponseEntity.ok(interactionService.getByDateRange(contactId, startDate, endDate));
        }
        
        if (limit != null && limit > 0) {
            return ResponseEntity.ok(interactionService.getRecentInteractions(contactId, limit));
        }
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "interactionDate"));
        Page<ContactInteractionResponse> interactions = interactionService.getByContactId(contactId, pageable);
        return ResponseEntity.ok(interactions.getContent());
    }

    @GetMapping("/recent")
    public ResponseEntity<List<ContactInteractionResponse>> getRecentInteractions(
            @PathVariable Long contactId,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(interactionService.getRecentInteractions(contactId, limit));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        interactionService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/stats/count")
    public ResponseEntity<Long> getInteractionCount(@PathVariable Long contactId) {
        return ResponseEntity.ok(interactionService.getInteractionCount(contactId));
    }

    @GetMapping("/stats/last-interaction")
    public ResponseEntity<Instant> getLastInteractionDate(@PathVariable Long contactId) {
        Instant lastDate = interactionService.getLastInteractionDate(contactId);
        return lastDate != null 
                ? ResponseEntity.ok(lastDate)
                : ResponseEntity.noContent().build();
    }
}

