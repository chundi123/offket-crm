package com.offket.aiservice.controller;

import com.offket.aiservice.dto.SentimentAnalysisRequest;
import com.offket.aiservice.dto.SentimentAnalysisResponse;
import com.offket.aiservice.service.SentimentAnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Sentiment Analysis", description = "AI-powered sentiment analysis APIs")
@RestController
@RequestMapping("/api/ai/sentiment-analysis")
@RequiredArgsConstructor
public class SentimentAnalysisController {

    private final SentimentAnalysisService sentimentAnalysisService;

    @Operation(summary = "Analyze sentiment")
    @PostMapping
    public ResponseEntity<SentimentAnalysisResponse> analyzeSentiment(@RequestBody SentimentAnalysisRequest request) {
        SentimentAnalysisResponse response = sentimentAnalysisService.analyzeSentiment(request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get sentiment analysis for ticket")
    @GetMapping("/ticket/{ticketId}")
    public ResponseEntity<SentimentAnalysisResponse> getSentimentAnalysis(@PathVariable Long ticketId) {
        SentimentAnalysisResponse response = sentimentAnalysisService.getSentimentAnalysis(ticketId);
        return ResponseEntity.ok(response);
    }
}

