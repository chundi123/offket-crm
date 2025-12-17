package com.offket.crm.controller;

import com.offket.crm.dto.PageResponse;
import com.offket.crm.dto.lead.AiLeadScoreDto;
import com.offket.crm.dto.lead.LeadRequest;
import com.offket.crm.dto.lead.LeadResponse;
import com.offket.crm.dto.deal.DealResponse;
import com.offket.crm.model.LeadStatus;
import com.offket.crm.service.LeadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/leads")
@PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SALES', 'ROLE_SALE', 'ROLE_SUPER_ADMIN')")
@Tag(name = "Lead Management", description = "APIs for managing leads")
public class LeadController {

    @Autowired
    private LeadService leadService;

    // CREATE
    @PostMapping
    @Operation(summary = "Create a new lead", description = "Creates a new lead with the provided details")
    public ResponseEntity<Map<String, Object>> createLead(@Valid @RequestBody LeadRequest request) {
        LeadResponse response = leadService.createLead(request);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("data", response);
        result.put("message", "Lead added successfully");
        return ResponseEntity.status(201).body(result);
    }

    // GET BY ID
    @GetMapping("/{id}")
    @Operation(summary = "Get lead by ID", description = "Retrieves a lead's details by their ID")
    public ResponseEntity<LeadResponse> getLeadById(
            @Parameter(description = "ID of the lead to retrieve") @PathVariable Long id) {
        LeadResponse response = leadService.getLead(id);
        return ResponseEntity.ok(response);
    }

    // GET ALL WITH PAGINATION
    @GetMapping
    @Operation(summary = "Get all leads", description = "Retrieves a paginated list of all leads")
    public ResponseEntity<PageResponse<LeadResponse>> getAllLeads(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String direction) {
        
        // Convert 1-based page to 0-based, and handle both 'limit' and 'size' parameters
        int pageSize = (size != null) ? size : ((limit != null) ? limit : 20);
        int pageNumber = Math.max(0, page - 1); // Convert 1-based to 0-based
        
        Pageable pageable;
        if (sort != null && !sort.isEmpty()) {
            Sort.Direction sortDirection = (direction != null && direction.equalsIgnoreCase("asc")) 
                ? Sort.Direction.ASC 
                : Sort.Direction.DESC;
            pageable = PageRequest.of(pageNumber, pageSize, Sort.by(sortDirection, sort));
        } else {
            pageable = PageRequest.of(pageNumber, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        }
        
        PageResponse<LeadResponse> response = leadService.listLeads(pageable);
        return ResponseEntity.ok(response);
    }
    
    // GET MY LEADS
    @GetMapping("/my")
    @Operation(summary = "Get my leads", description = "Retrieves leads assigned to the current user")
    public ResponseEntity<PageResponse<LeadResponse>> getMyLeads(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit) {
        int pageSize = limit;
        int pageNumber = Math.max(0, page - 1);
        Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        PageResponse<LeadResponse> response = leadService.listLeads(pageable);
        return ResponseEntity.ok(response);
    }
    
    // GET LEAD SOURCES
    @GetMapping("/sources")
    @Operation(summary = "Get lead sources", description = "Retrieves available lead sources")
    public ResponseEntity<java.util.List<String>> getLeadSources() {
        java.util.List<String> sources = java.util.Arrays.asList(
            "WEBSITE", "EMAIL", "PHONE", "SOCIAL_MEDIA", "REFERRAL", "OTHER"
        );
        return ResponseEntity.ok(sources);
    }

    // UPDATE
    @PutMapping("/{id}")
    @Operation(summary = "Update lead", description = "Updates a lead's details by their ID")
    public ResponseEntity<Map<String, Object>> updateLead(
            @Parameter(description = "ID of the lead to update") @PathVariable Long id,
            @Valid @RequestBody LeadRequest request) {
        LeadResponse response = leadService.updateLead(id, request);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("data", response);
        result.put("message", "Lead updated successfully");
        return ResponseEntity.ok(result);
    }

    // DELETE
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete lead", description = "Deletes a lead by their ID")
    public ResponseEntity<Map<String, Object>> deleteLead(
            @Parameter(description = "ID of the lead to delete") @PathVariable Long id) {
        leadService.deleteLead(id);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("message", "Lead deleted successfully");
        return ResponseEntity.ok(result);
    }

    // ASSIGN LEAD TO USER
    @PutMapping("/{leadId}/assign/{userId}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPER_ADMIN')")
    @Operation(summary = "Assign lead to user", description = "Assigns a lead to a specific user")
    public ResponseEntity<LeadResponse> assignLead(
            @Parameter(description = "ID of the lead to assign") @PathVariable Long leadId,
            @Parameter(description = "ID of the user to assign the lead to") @PathVariable Long userId) {
        LeadResponse response = leadService.assignLeadToUser(leadId, userId);
        return ResponseEntity.ok(response);
    }

    // UPDATE LEAD STATUS
    @PutMapping("/{leadId}/status/{status}")
    @Operation(summary = "Update lead status", description = "Updates a lead's status")
    public ResponseEntity<LeadResponse> updateLeadStatus(
            @Parameter(description = "ID of the lead to update") @PathVariable Long leadId,
            @Parameter(description = "New status for the lead") @PathVariable LeadStatus status) {
        LeadResponse response = leadService.updateLeadStatus(leadId, status);
        return ResponseEntity.ok(response);
    }

    // CONVERT LEAD TO DEAL
    @PostMapping("/{id}/convert")
    @Operation(summary = "Convert lead to deal", description = "Converts a lead to a deal")
    public ResponseEntity<DealResponse> convertLeadToDeal(
            @Parameter(description = "ID of the lead to convert") @PathVariable Long id,
            @RequestHeader("X-Performed-By") String performedBy) {
        DealResponse response = leadService.convertLeadToDeal(id, performedBy);
        return ResponseEntity.ok(response);
    }
    
    // GET AI LEAD SCORE
    @GetMapping("/{id}/score")
    @Operation(summary = "Get AI lead score", description = "Retrieves the AI calculated score for a lead")
    public ResponseEntity<AiLeadScoreDto> getLeadScore(
            @Parameter(description = "ID of the lead to score") @PathVariable Long id) {
        AiLeadScoreDto response = leadService.getLeadScore(id);
        return ResponseEntity.ok(response);
    }
    
    // RECALCULATE ALL LEAD SCORES
    @PostMapping("/recalculate-scores")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPER_ADMIN')")
    @Operation(summary = "Recalculate all lead scores", description = "Recalculates AI scores for all leads")
    public ResponseEntity<Void> recalculateAllLeadScores() {
        leadService.recalculateAllLeadScores();
        return ResponseEntity.ok().build();
    }
}