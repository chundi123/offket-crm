package com.offket.aiservice.controller;

import com.offket.aiservice.dto.DealPredictionRequest;
import com.offket.aiservice.dto.DealPredictionResponse;
import com.offket.aiservice.service.DealPredictionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Deal Prediction", description = "AI-powered deal prediction APIs")
@RestController
@RequestMapping("/api/ai/deal-prediction")
@RequiredArgsConstructor
public class DealPredictionController {

    private final DealPredictionService dealPredictionService;

    @Operation(summary = "Predict deal outcome")
    @PostMapping
    public ResponseEntity<DealPredictionResponse> predictDeal(@RequestBody DealPredictionRequest request) {
        DealPredictionResponse response = dealPredictionService.predictDeal(request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get deal prediction")
    @GetMapping("/{dealId}")
    public ResponseEntity<DealPredictionResponse> getDealPrediction(@PathVariable Long dealId) {
        DealPredictionResponse response = dealPredictionService.getDealPrediction(dealId);
        return ResponseEntity.ok(response);
    }
}

