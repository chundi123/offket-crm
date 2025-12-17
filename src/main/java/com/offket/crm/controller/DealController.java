package com.offket.crm.controller;

import com.offket.crm.dto.PageResponse;
import com.offket.crm.dto.deal.AiDealProbabilityDto;
import com.offket.crm.dto.deal.DealPipelineStageUpdateRequest;
import com.offket.crm.dto.deal.DealRequest;
import com.offket.crm.dto.deal.DealResponse;
import com.offket.crm.model.DealStage;
import com.offket.crm.service.DealService;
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
@RequestMapping("/api/deals")
@PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SALES', 'ROLE_SALE', 'ROLE_SUPER_ADMIN')")
public class DealController {

    @Autowired
    private DealService dealService;

    // CREATE
    @PostMapping
    public ResponseEntity<Map<String, Object>> createDeal(@Valid @RequestBody DealRequest request) {
        DealResponse response = dealService.createDeal(request);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("data", response);
        result.put("message", "Deal added successfully");
        return ResponseEntity.status(201).body(result);
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<DealResponse> getDealById(@PathVariable Long id) {
        DealResponse response = dealService.getDeal(id);
        return ResponseEntity.ok(response);
    }

    // GET ALL WITH PAGINATION
    @GetMapping
    public ResponseEntity<PageResponse<DealResponse>> getAllDeals(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String direction,
            @RequestParam(required = false) String stage,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long assignedTo) {
        
        // Convert 1-based page to 0-based
        int pageNumber = Math.max(0, page - 1);
        
        Pageable pageable;
        if (sort != null && !sort.isEmpty()) {
            Sort.Direction sortDirection = (direction != null && direction.equalsIgnoreCase("asc")) 
                ? Sort.Direction.ASC 
                : Sort.Direction.DESC;
            // Map frontend sort fields to entity fields
            String sortField = sort;
            if ("value".equalsIgnoreCase(sort)) {
                sortField = "amount";
            } else if ("contact".equalsIgnoreCase(sort)) {
                sortField = "contactId";
            } else if ("probability".equalsIgnoreCase(sort)) {
                // Probability is in AiDealProbability, default to createdAt for now
                sortField = "createdAt";
            }
            pageable = PageRequest.of(pageNumber, size, Sort.by(sortDirection, sortField));
        } else {
            pageable = PageRequest.of(pageNumber, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        }
        
        PageResponse<DealResponse> response = dealService.listDeals(pageable);
        return ResponseEntity.ok(response);
    }
    
    // GET MY DEALS
    @GetMapping("/my")
    public ResponseEntity<PageResponse<DealResponse>> getMyDeals(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        int pageNumber = Math.max(0, page - 1);
        Pageable pageable = PageRequest.of(pageNumber, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        PageResponse<DealResponse> response = dealService.listDeals(pageable);
        return ResponseEntity.ok(response);
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateDeal(
            @PathVariable Long id,
            @Valid @RequestBody DealRequest request) {
        DealResponse response = dealService.updateDeal(id, request);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("data", response);
        result.put("message", "Deal updated successfully");
        return ResponseEntity.ok(result);
    }

    // DELETE
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPER_ADMIN')")
    public ResponseEntity<Map<String, Object>> deleteDeal(@PathVariable Long id) {
        dealService.deleteDeal(id);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("message", "Deal deleted successfully");
        return ResponseEntity.ok(result);
    }

    // ASSIGN DEAL TO USER
    @PutMapping("/{dealId}/assign/{userId}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPER_ADMIN')")
    public ResponseEntity<DealResponse> assignDeal(
            @PathVariable Long dealId,
            @PathVariable Long userId) {
        DealResponse response = dealService.assignDealToUser(dealId, userId);
        return ResponseEntity.ok(response);
    }

    // UPDATE DEAL STAGE
    @PutMapping("/{dealId}/stage/{stage}")
    public ResponseEntity<DealResponse> updateDealStage(
            @PathVariable Long dealId,
            @PathVariable DealStage stage) {
        DealResponse response = dealService.updateDealStage(dealId, stage);
        return ResponseEntity.ok(response);
    }

    // UPDATE DEAL PIPELINE STAGE
    @PutMapping("/{dealId}/pipeline-stage")
    public ResponseEntity<DealResponse> updateDealPipelineStage(
            @PathVariable Long dealId,
            @Valid @RequestBody DealPipelineStageUpdateRequest request) {
        DealResponse response = dealService.updateDealPipelineStage(dealId, request.getPipelineStageId());
        return ResponseEntity.ok(response);
    }

    // GET DEAL PROBABILITY
    @GetMapping("/{dealId}/probability")
    public ResponseEntity<AiDealProbabilityDto> getDealProbability(@PathVariable Long dealId) {
        AiDealProbabilityDto response = dealService.getDealProbability(dealId);
        return ResponseEntity.ok(response);
    }

    // RECALCULATE ALL DEAL PROBABILITIES
    @PostMapping("/recalculate-all-probabilities")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPER_ADMIN')")
    public ResponseEntity<Void> recalculateAllDealProbabilities() {
        dealService.recalculateAllDealProbabilities();
        return ResponseEntity.ok().build();
    }
}