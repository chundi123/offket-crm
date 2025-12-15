package com.offket.contactservice.controller;

import com.offket.contactservice.dto.*;
import com.offket.contactservice.model.ContactStatus;
import com.offket.contactservice.service.ContactService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contacts")
@RequiredArgsConstructor
public class ContactController {

    private final ContactService contactService;

    @PostMapping
    public ResponseEntity<ContactResponse> create(@Valid @RequestBody ContactRequest request) {
        return ResponseEntity.status(201).body(contactService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ContactResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody ContactUpdateRequest request) {
        return ResponseEntity.ok(contactService.update(id, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContactResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(contactService.getById(id));
    }

    @GetMapping
    public ResponseEntity<Page<ContactResponse>> list(
            @RequestParam(required = false) ContactStatus status,
            @RequestParam(required = false) Long ownerUserId,
            @RequestParam(required = false) Long organizationId,
            @RequestParam(required = false) Long teamId,
            @RequestParam(required = false) String searchTerm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") Sort.Direction sortDir) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDir, sortBy));
        Page<ContactResponse> contacts = contactService.list(
                status, ownerUserId, organizationId, teamId, searchTerm, pageable);
        return ResponseEntity.ok(contacts);
    }

    @GetMapping("/directory")
    public ResponseEntity<ContactDirectoryResponse> getDirectory(
            @RequestParam(required = false) ContactStatus status,
            @RequestParam(required = false) Long ownerUserId,
            @RequestParam(required = false) Long organizationId,
            @RequestParam(required = false) Long teamId,
            @RequestParam(required = false) String searchTerm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") Sort.Direction sortDir) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDir, sortBy));
        ContactDirectoryResponse directory = contactService.getDirectory(
                status, ownerUserId, organizationId, teamId, searchTerm, pageable);
        return ResponseEntity.ok(directory);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        contactService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/assign")
    public ResponseEntity<ContactResponse> assignToUser(
            @PathVariable Long id,
            @RequestParam Long userId) {
        return ResponseEntity.ok(contactService.assignToUser(id, userId));
    }

    // Lead & Deal mapping endpoints
    @PutMapping("/{id}/lead/{leadId}")
    public ResponseEntity<ContactResponse> mapToLead(
            @PathVariable Long id,
            @PathVariable Long leadId) {
        return ResponseEntity.ok(contactService.mapToLead(id, leadId));
    }

    @PutMapping("/{id}/deal/{dealId}")
    public ResponseEntity<ContactResponse> mapToDeal(
            @PathVariable Long id,
            @PathVariable Long dealId) {
        return ResponseEntity.ok(contactService.mapToDeal(id, dealId));
    }

    @PutMapping("/{id}/mapping")
    public ResponseEntity<ContactResponse> updateLeadDealMapping(
            @PathVariable Long id,
            @Valid @RequestBody LeadDealMappingRequest request) {
        return ResponseEntity.ok(contactService.updateLeadDealMapping(id, request));
    }

    @GetMapping("/by-lead/{leadId}")
    public ResponseEntity<List<ContactResponse>> getContactsByLead(@PathVariable Long leadId) {
        return ResponseEntity.ok(contactService.getContactsByLead(leadId));
    }

    @GetMapping("/by-deal/{dealId}")
    public ResponseEntity<List<ContactResponse>> getContactsByDeal(@PathVariable Long dealId) {
        return ResponseEntity.ok(contactService.getContactsByDeal(dealId));
    }

    // Statistics endpoints
    @GetMapping("/stats/count")
    public ResponseEntity<Long> getContactCount(@RequestParam(required = false) ContactStatus status) {
        Long count = status != null 
                ? contactService.getContactCount(status)
                : contactService.getContactCount(ContactStatus.ACTIVE);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/stats/with-lead")
    public ResponseEntity<Long> getContactsWithLeadCount() {
        return ResponseEntity.ok(contactService.getContactsWithLeadCount());
    }

    @GetMapping("/stats/with-deal")
    public ResponseEntity<Long> getContactsWithDealCount() {
        return ResponseEntity.ok(contactService.getContactsWithDealCount());
    }
}

