package com.offket.ticketservice.controller;

import com.offket.ticketservice.dto.EscalationRuleRequest;
import com.offket.ticketservice.dto.EscalationRuleResponse;
import com.offket.ticketservice.model.EscalationRule;
import com.offket.ticketservice.repository.EscalationRuleRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/escalation-rules")
@RequiredArgsConstructor
public class EscalationRuleController {

    private final EscalationRuleRepository escalationRuleRepository;

    @PostMapping
    public ResponseEntity<EscalationRuleResponse> create(@Valid @RequestBody EscalationRuleRequest request) {
        EscalationRule rule = EscalationRule.builder()
                .priority(request.getPriority())
                .escalationAfterMinutes(request.getEscalationAfterMinutes())
                .escalateToUserId(request.getEscalateToUserId())
                .escalateToQueueId(request.getEscalateToQueueId())
                .increasePriority(request.getIncreasePriority() != null ? request.getIncreasePriority() : true)
                .isActive(true)
                .organizationId(request.getOrganizationId())
                .build();

        EscalationRule saved = escalationRuleRepository.save(rule);
        return ResponseEntity.status(201).body(toResponse(saved));
    }

    @GetMapping
    public ResponseEntity<List<EscalationRuleResponse>> list() {
        List<EscalationRule> rules = escalationRuleRepository.findByIsActiveTrue();
        return ResponseEntity.ok(rules.stream()
                .map(this::toResponse)
                .collect(Collectors.toList()));
    }

    @PutMapping("/{id}/toggle")
    public ResponseEntity<EscalationRuleResponse> toggle(@PathVariable Long id) {
        EscalationRule rule = escalationRuleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Escalation rule not found"));
        rule.setIsActive(!rule.getIsActive());
        EscalationRule saved = escalationRuleRepository.save(rule);
        return ResponseEntity.ok(toResponse(saved));
    }

    private EscalationRuleResponse toResponse(EscalationRule rule) {
        return EscalationRuleResponse.builder()
                .id(rule.getId())
                .priority(rule.getPriority())
                .escalationAfterMinutes(rule.getEscalationAfterMinutes())
                .escalateToUserId(rule.getEscalateToUserId())
                .escalateToQueueId(rule.getEscalateToQueueId())
                .increasePriority(rule.getIncreasePriority())
                .isActive(rule.getIsActive())
                .organizationId(rule.getOrganizationId())
                .createdAt(rule.getCreatedAt())
                .updatedAt(rule.getUpdatedAt())
                .build();
    }
}

