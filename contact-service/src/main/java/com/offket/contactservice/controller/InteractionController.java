package com.offket.contactservice.controller;

import com.offket.contactservice.dto.ContactInteractionResponse;
import com.offket.contactservice.service.ContactInteractionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interactions")
@RequiredArgsConstructor
public class InteractionController {

    private final ContactInteractionService interactionService;

    @GetMapping("/by-entity/{entityType}/{entityId}")
    public ResponseEntity<List<ContactInteractionResponse>> getByRelatedEntity(
            @PathVariable String entityType,
            @PathVariable Long entityId) {
        return ResponseEntity.ok(interactionService.getByRelatedEntity(entityType, entityId));
    }
}

