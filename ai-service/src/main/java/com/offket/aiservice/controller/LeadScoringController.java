package com.offket.aiservice.controller;

import com.offket.aiservice.dto.LeadScoreRequest;
import com.offket.aiservice.dto.LeadScoreResponse;
import com.offket.aiservice.service.LeadScoringService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Lead Scoring", description = "AI-powered lead scoring APIs")
@RestController
@RequestMapping("/api/ai/lead-scoring")
@RequiredArgsConstructor
public class LeadScoringController {

    private final LeadScoringService leadScoringService;

    @Operation(summary = "Score a lead")
    @PostMapping
    public ResponseEntity<LeadScoreResponse> scoreLead(@RequestBody LeadScoreRequest request) {
        LeadScoreResponse response = leadScoringService.scoreLead(request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get lead score")
    @GetMapping("/{leadId}")
    public ResponseEntity<LeadScoreResponse> getLeadScore(@PathVariable Long leadId) {
        LeadScoreResponse response = leadScoringService.getLeadScore(leadId);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Recalculate all lead scores")
    @PostMapping("/recalculate-all")
    public ResponseEntity<Void> recalculateAllScores() {
        leadScoringService.recalculateAllScores();
        return ResponseEntity.ok().build();
    }
}

