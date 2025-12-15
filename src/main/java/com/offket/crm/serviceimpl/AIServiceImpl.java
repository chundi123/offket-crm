package com.offket.crm.serviceimpl;

import com.offket.crm.dto.lead.AiLeadScoreDto;
import com.offket.crm.dto.deal.AiDealProbabilityDto;
import com.offket.crm.model.*;
import com.offket.crm.service.AIService;
import com.offket.crm.service.AiLeadScoringService;
import com.offket.crm.service.AiDealProbabilityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AIServiceImpl implements AIService {

    @Autowired
    private AiLeadScoringService aiLeadScoringService;
    
    @Autowired
    private AiDealProbabilityService aiDealProbabilityService;

    // Lead scoring algorithm
    @Override
    public AiLeadScoreDto scoreLead(Lead lead) {
        return aiLeadScoringService.scoreLead(lead);
    }

    @Override
    public void updateLeadScore(Lead lead) {
        aiLeadScoringService.updateLeadScore(lead);
    }

    @Override
    public List<AiLeadScoreDto> scoreMultipleLeads(List<Lead> leads) {
        List<AiLeadScoreDto> scores = new ArrayList<>();
        for (Lead lead : leads) {
            scores.add(scoreLead(lead));
        }
        return scores;
    }

    // Deal probability prediction
    @Override
    public AiDealProbabilityDto predictDealProbability(Deal deal) {
        return aiDealProbabilityService.calculateDealProbability(deal);
    }

    @Override
    public void updateDealProbability(Deal deal) {
        aiDealProbabilityService.updateDealProbability(deal);
    }

    @Override
    public List<AiDealProbabilityDto> predictMultipleDealProbabilities(List<Deal> deals) {
        List<AiDealProbabilityDto> probabilities = new ArrayList<>();
        for (Deal deal : deals) {
            probabilities.add(predictDealProbability(deal));
        }
        return probabilities;
    }

    // Ticket sentiment analysis
    @Override
    public String analyzeTicketSentiment(Ticket ticket) {
        double score = getSentimentScore(ticket);
        if (score >= 0.7) {
            return "Very Positive";
        } else if (score >= 0.3) {
            return "Positive";
        } else if (score >= -0.3) {
            return "Neutral";
        } else if (score >= -0.7) {
            return "Negative";
        } else {
            return "Very Negative";
        }
    }

    @Override
    public double getSentimentScore(Ticket ticket) {
        if (ticket == null || ticket.getDescription() == null) {
            return 0.0;
        }
        
        String text = ticket.getDescription().toLowerCase();
        double score = 0.0;
        int wordCount = 0;
        
        // Positive words
        String[] positiveWords = {
            "good", "great", "excellent", "amazing", "wonderful", "fantastic", "brilliant",
            "outstanding", "perfect", "love", "like", "happy", "pleased", "satisfied",
            "thank", "thanks", "appreciate", "helpful", "efficient", "quick", "fast"
        };
        
        // Negative words
        String[] negativeWords = {
            "bad", "terrible", "awful", "horrible", "worst", "hate", "dislike", "angry",
            "frustrated", "annoyed", "upset", "disappointed", "sad", "unhappy", "poor",
            "slow", "inefficient", "broken", "problem", "issue", "error", "bug", "fail",
            "complaint", "refund", "cancel", "wrong", "difficult", "confusing"
        };
        
        // Intensifiers
        String[] intensifiers = {"very", "extremely", "really", "absolutely", "incredibly"};
        
        String[] words = text.split("\\s+");
        boolean intensified = false;
        
        for (String word : words) {
            // Remove punctuation
            word = word.replaceAll("[^a-zA-Z]", "");
            
            // Check for intensifiers
            for (String intensifier : intensifiers) {
                if (word.equals(intensifier)) {
                    intensified = true;
                    break;
                }
            }
            
            // Check for positive words
            for (String positiveWord : positiveWords) {
                if (word.equals(positiveWord)) {
                    double increment = intensified ? 0.2 : 0.1;
                    score += increment;
                    wordCount++;
                    intensified = false;
                    break;
                }
            }
            
            // Check for negative words
            for (String negativeWord : negativeWords) {
                if (word.equals(negativeWord)) {
                    double decrement = intensified ? 0.2 : 0.1;
                    score -= decrement;
                    wordCount++;
                    intensified = false;
                    break;
                }
            }
        }
        
        // Normalize score
        if (wordCount > 0) {
            score = score / wordCount;
        }
        
        // Clamp between -1 and 1
        return Math.max(-1.0, Math.min(1.0, score));
    }

    @Override
    public String getSentimentLabel(Ticket ticket) {
        return analyzeTicketSentiment(ticket);
    }

    // Smart ticket reply generation
    @Override
    public String generateSmartReply(Ticket ticket) {
        if (ticket == null) {
            return "Thank you for contacting us. We will look into your request and get back to you soon.";
        }
        
        String subject = ticket.getSubject() != null ? ticket.getSubject().toLowerCase() : "";
        String description = ticket.getDescription() != null ? ticket.getDescription().toLowerCase() : "";
        String fullText = subject + " " + description;
        
        // Determine urgency based on keywords
        boolean isUrgent = fullText.contains("urgent") || fullText.contains("asap") || 
                          fullText.contains("emergency") || fullText.contains("immediately");
        
        // Determine category based on keywords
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
        
        // Generate reply based on category and urgency
        StringBuilder reply = new StringBuilder();
        reply.append("Dear Customer,\n\n");
        
        switch (category) {
            case "billing":
                reply.append("Thank you for reaching out regarding your billing inquiry. ");
                if (isUrgent) {
                    reply.append("We understand this is urgent and are prioritizing your request. ");
                }
                reply.append("Our billing department is reviewing your account and will contact you within ");
                reply.append(isUrgent ? "2 business hours" : "1 business day");
                reply.append(" with a resolution.\n\n");
                break;
                
            case "technical":
                reply.append("Thank you for reporting this technical issue. ");
                if (isUrgent) {
                    reply.append("We recognize the importance of resolving this quickly. ");
                }
                reply.append("Our technical team has been notified and is investigating the problem. ");
                reply.append("You can expect an update within ");
                reply.append(isUrgent ? "1 business hour" : "24 business hours");
                reply.append(".\n\n");
                break;
                
            case "account":
                reply.append("Thank you for contacting us about your account. ");
                reply.append("We are looking into your request and will provide assistance shortly. ");
                reply.append("Typically, account-related inquiries are resolved within 24 business hours.\n\n");
                break;
                
            case "feature":
                reply.append("Thank you for your feature suggestion. ");
                reply.append("We appreciate your input and have forwarded your request to our product team ");
                reply.append("for consideration in future releases.\n\n");
                break;
                
            default:
                reply.append("Thank you for contacting our support team. ");
                if (isUrgent) {
                    reply.append("We understand this is time-sensitive and are treating it with high priority. ");
                }
                reply.append("We have received your request and will respond with a detailed solution within ");
                reply.append(isUrgent ? "4 business hours" : "1 business day");
                reply.append(".\n\n");
                break;
        }
        
        // Add sentiment-aware closing
        double sentiment = getSentimentScore(ticket);
        if (sentiment < -0.5) {
            reply.append("We apologize for any inconvenience this may have caused and appreciate your patience ");
            reply.append("as we work to resolve this matter.\n\n");
        }
        
        reply.append("Best regards,\n");
        reply.append("Customer Support Team");
        
        return reply.toString();
    }

    @Override
    public List<String> generateMultipleReplies(Ticket ticket, int count) {
        List<String> replies = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            replies.add(generateSmartReply(ticket));
        }
        return replies;
    }
}