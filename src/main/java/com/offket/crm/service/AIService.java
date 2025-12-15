package com.offket.crm.service;

import com.offket.crm.dto.lead.AiLeadScoreDto;
import com.offket.crm.dto.deal.AiDealProbabilityDto;
import com.offket.crm.model.Lead;
import com.offket.crm.model.Deal;
import com.offket.crm.model.Ticket;

import java.util.List;

public interface AIService {
    
    // Lead scoring algorithm
    AiLeadScoreDto scoreLead(Lead lead);
    void updateLeadScore(Lead lead);
    List<AiLeadScoreDto> scoreMultipleLeads(List<Lead> leads);
    
    // Deal probability prediction
    AiDealProbabilityDto predictDealProbability(Deal deal);
    void updateDealProbability(Deal deal);
    List<AiDealProbabilityDto> predictMultipleDealProbabilities(List<Deal> deals);
    
    // Ticket sentiment analysis
    String analyzeTicketSentiment(Ticket ticket);
    double getSentimentScore(Ticket ticket);
    String getSentimentLabel(Ticket ticket);
    
    // Smart ticket reply generation
    String generateSmartReply(Ticket ticket);
    List<String> generateMultipleReplies(Ticket ticket, int count);
}