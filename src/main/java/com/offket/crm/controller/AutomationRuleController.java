package com.offket.crm.controller;

import com.offket.crm.dto.automation.AutomationRuleRequest;
import com.offket.crm.dto.automation.AutomationRuleResponse;
import com.offket.crm.dto.PageResponse;
import com.offket.crm.model.AutomationRule;
import com.offket.crm.model.EntityType;
import com.offket.crm.service.AutomationRuleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/automation-rules")
@RequiredArgsConstructor
public class AutomationRuleController {

    private final AutomationRuleService automationRuleService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPER_ADMIN')")
    public ResponseEntity<AutomationRuleResponse> createRule(
            @Valid @RequestBody AutomationRuleRequest request,
            Authentication authentication) {
        Long userId = getUserIdFromAuthentication(authentication);
        AutomationRuleResponse response = automationRuleService.createRule(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPER_ADMIN')")
    public ResponseEntity<AutomationRuleResponse> updateRule(
            @PathVariable Long id,
            @Valid @RequestBody AutomationRuleRequest request) {
        AutomationRuleResponse response = automationRuleService.updateRule(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPER_ADMIN')")
    public ResponseEntity<Void> deleteRule(@PathVariable Long id) {
        automationRuleService.deleteRule(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<AutomationRuleResponse> getRuleById(@PathVariable Long id) {
        AutomationRuleResponse response = automationRuleService.getRuleById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<PageResponse<AutomationRuleResponse>> getAllRules(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        PageResponse<AutomationRuleResponse> response = new PageResponse<>(
                automationRuleService.getAllRules(pageable).getContent(),
                page,
                size,
                automationRuleService.getAllRules(pageable).getTotalElements(),
                automationRuleService.getAllRules(pageable).getTotalPages()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/entity/{entityType}")
    public ResponseEntity<List<AutomationRuleResponse>> getRulesByEntityType(
            @PathVariable EntityType entityType) {
        List<AutomationRuleResponse> response = automationRuleService.getActiveRulesByEntityType(entityType);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/trigger/{triggerType}")
    public ResponseEntity<List<AutomationRuleResponse>> getRulesByTriggerType(
            @PathVariable AutomationRule.AutomationTriggerType triggerType) {
        List<AutomationRuleResponse> response = automationRuleService.getActiveRulesByTriggerType(triggerType);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/toggle")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPER_ADMIN')")
    public ResponseEntity<Void> toggleRuleStatus(
            @PathVariable Long id,
            @RequestParam Boolean isActive) {
        automationRuleService.toggleRuleStatus(id, isActive);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/execute")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPER_ADMIN')")
    public ResponseEntity<Void> executeRule(
            @PathVariable Long id,
            @RequestBody Map<String, Object> context) {
        automationRuleService.executeRule(id, context);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/test/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPER_ADMIN')")
    public ResponseEntity<AutomationRuleResponse> testRule(
            @PathVariable Long id,
            @RequestBody Map<String, Object> testContext) {
        AutomationRuleResponse response = automationRuleService.testRule(id, testContext);
        return ResponseEntity.ok(response);
    }

    private Long getUserIdFromAuthentication(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof org.springframework.security.core.userdetails.UserDetails) {
            // Extract user ID from authentication
            // This is a placeholder - adjust based on your authentication setup
            return 1L; // TODO: Get actual user ID from authentication
        }
        return 1L;
    }
}

