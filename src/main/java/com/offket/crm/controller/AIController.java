package com.offket.crm.controller;

import com.offket.crm.dto.lead.AiLeadScoreDto;
import com.offket.crm.dto.deal.AiDealProbabilityDto;
import com.offket.crm.dto.ai.SentimentAnalysisResponse;
import com.offket.crm.dto.ai.SmartReplyResponse;
import com.offket.crm.model.Lead;
import com.offket.crm.model.Deal;
import com.offket.crm.model.Ticket;
import com.offket.crm.service.AIService;
import com.offket.crm.repository.LeadRepository;
import com.offket.crm.repository.DealRepository;
import com.offket.crm.repository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
public class AIController {

    @Autowired
    private AIService aiService;
    
    @Autowired
    private LeadRepository leadRepository;
    
    @Autowired
    private DealRepository dealRepository;
    
    @Autowired
    private TicketRepository ticketRepository;

    // Lead scoring endpoints
    @PostMapping("/leads/{id}/score")
    @SuppressWarnings("null")
    public ResponseEntity<AiLeadScoreDto> scoreLead(@PathVariable Long id) {
        Lead lead = leadRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lead not found with id: " + id));
        
        AiLeadScoreDto score = aiService.scoreLead(lead);
        return ResponseEntity.ok(score);
    }
    
    @PostMapping("/leads/{id}/update-score")
    @SuppressWarnings("null")
    public ResponseEntity<String> updateLeadScore(@PathVariable Long id) {
        Lead lead = leadRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lead not found with id: " + id));
        
        aiService.updateLeadScore(lead);
        return ResponseEntity.ok("Lead score updated successfully");
    }
    
    @PostMapping("/leads/score-batch")
    @SuppressWarnings("null")
    public ResponseEntity<List<AiLeadScoreDto>> scoreMultipleLeads(@RequestBody List<Long> leadIds) {
        List<Lead> leads = leadRepository.findAllById(leadIds);
        List<AiLeadScoreDto> scores = aiService.scoreMultipleLeads(leads);
        return ResponseEntity.ok(scores);
    }

    // Deal probability endpoints
    @PostMapping("/deals/{id}/predict")
    @SuppressWarnings("null")
    public ResponseEntity<AiDealProbabilityDto> predictDealProbability(@PathVariable Long id) {
        Deal deal = dealRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Deal not found with id: " + id));
        
        AiDealProbabilityDto probability = aiService.predictDealProbability(deal);
        return ResponseEntity.ok(probability);
    }
    
    @PostMapping("/deals/{id}/update-probability")
    @SuppressWarnings("null")
    public ResponseEntity<String> updateDealProbability(@PathVariable Long id) {
        Deal deal = dealRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Deal not found with id: " + id));
        
        aiService.updateDealProbability(deal);
        return ResponseEntity.ok("Deal probability updated successfully");
    }
    
    @PostMapping("/deals/predict-batch")
    @SuppressWarnings("null")
    public ResponseEntity<List<AiDealProbabilityDto>> predictMultipleDealProbabilities(@RequestBody List<Long> dealIds) {
        List<Deal> deals = dealRepository.findAllById(dealIds);
        List<AiDealProbabilityDto> probabilities = aiService.predictMultipleDealProbabilities(deals);
        return ResponseEntity.ok(probabilities);
    }

    // Ticket sentiment analysis endpoints
    @PostMapping("/tickets/{id}/sentiment")
    @SuppressWarnings("null")
    public ResponseEntity<SentimentAnalysisResponse> analyzeTicketSentiment(@PathVariable Long id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found with id: " + id));
        
        String sentimentLabel = aiService.analyzeTicketSentiment(ticket);
        double sentimentScore = aiService.getSentimentScore(ticket);
        
        SentimentAnalysisResponse response = SentimentAnalysisResponse.builder()
                .ticketId(id)
                .sentimentLabel(sentimentLabel)
                .sentimentScore(sentimentScore)
                .confidenceLevel(sentimentScore > 0.8 ? "High" : sentimentScore > 0.5 ? "Medium" : "Low")
                .build();
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/tickets/{id}/sentiment-score")
    @SuppressWarnings("null")
    public ResponseEntity<Double> getTicketSentimentScore(@PathVariable Long id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found with id: " + id));
        
        double sentimentScore = aiService.getSentimentScore(ticket);
        return ResponseEntity.ok(sentimentScore);
    }

    // Smart ticket reply generation endpoints
    @PostMapping("/tickets/{id}/generate-reply")
    @SuppressWarnings("null")
    public ResponseEntity<SmartReplyResponse> generateSmartReply(@PathVariable Long id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found with id: " + id));
        
        String primaryReply = aiService.generateSmartReply(ticket);
        List<String> alternativeReplies = aiService.generateMultipleReplies(ticket, 2);
        
        // Determine category and urgency
        String subject = ticket.getSubject() != null ? ticket.getSubject().toLowerCase() : "";
        String description = ticket.getDescription() != null ? ticket.getDescription().toLowerCase() : "";
        String fullText = subject + " " + description;
        
        boolean isUrgent = fullText.contains("urgent") || fullText.contains("asap") || 
                          fullText.contains("emergency") || fullText.contains("immediately");
        
        String category = "general";
        if (fullText.contains("billing") || fullText.contains("payment") || fullText.contains("invoice")) {
            category = "billing";
        } else if (fullText.contains("technical") || fullText.contains("error") || 
                  fullText.contains("bug") || fullText.contains("problem")) {
            category = "technical";
        } else if (fullText.contains("account") || fullText.contains("login") || 
                  fullText.contains("password") || fullText.contains("access")) {
            category = "account";
        } else if (fullText.contains("feature") || fullText.contains("request") || 
                  fullText.contains("suggestion")) {
            category = "feature";
        }
        
        SmartReplyResponse response = SmartReplyResponse.builder()
                .ticketId(id)
                .primaryReply(primaryReply)
                .alternativeReplies(alternativeReplies)
                .category(category)
                .isUrgent(isUrgent)
                .confidenceScore(0.85) // Placeholder confidence score
                .build();
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/tickets/{id}/generate-replies")
    @SuppressWarnings("null")
    public ResponseEntity<List<String>> generateMultipleReplies(
            @PathVariable Long id, 
            @RequestParam(defaultValue = "3") int count) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found with id: " + id));
        
        List<String> replies = aiService.generateMultipleReplies(ticket, count);
        return ResponseEntity.ok(replies);
    }
}