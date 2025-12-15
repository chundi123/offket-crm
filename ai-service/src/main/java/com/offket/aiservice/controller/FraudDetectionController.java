package com.offket.aiservice.controller;

import com.offket.aiservice.dto.FraudDetectionRequest;
import com.offket.aiservice.dto.FraudDetectionResponse;
import com.offket.aiservice.service.FraudDetectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Fraud Detection", description = "AI-powered fraud detection APIs")
@RestController
@RequestMapping("/api/ai/fraud-detection")
@RequiredArgsConstructor
public class FraudDetectionController {

    private final FraudDetectionService fraudDetectionService;

    @Operation(summary = "Detect fraud")
    @PostMapping
    public ResponseEntity<FraudDetectionResponse> detectFraud(@RequestBody FraudDetectionRequest request) {
        FraudDetectionResponse response = fraudDetectionService.detectFraud(request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get fraud detection")
    @GetMapping("/{entityType}/{entityId}")
    public ResponseEntity<FraudDetectionResponse> getFraudDetection(
            @PathVariable String entityType,
            @PathVariable Long entityId) {
        FraudDetectionResponse response = fraudDetectionService.getFraudDetection(entityType, entityId);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get high-risk frauds")
    @GetMapping("/high-risk")
    public ResponseEntity<List<FraudDetectionResponse>> getHighRiskFrauds() {
        List<FraudDetectionResponse> responses = fraudDetectionService.getHighRiskFrauds();
        return ResponseEntity.ok(responses);
    }

    @Operation(summary = "Review fraud detection")
    @PostMapping("/{id}/review")
    public ResponseEntity<FraudDetectionResponse> reviewFraud(
            @PathVariable Long id,
            @RequestParam String reviewStatus,
            @RequestParam Long reviewedBy) {
        FraudDetectionResponse response = fraudDetectionService.reviewFraud(id, reviewStatus, reviewedBy);
        return ResponseEntity.ok(response);
    }
}

