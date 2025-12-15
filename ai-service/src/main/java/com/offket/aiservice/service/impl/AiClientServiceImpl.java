package com.offket.aiservice.service.impl;

import com.offket.aiservice.service.AiClientService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Random;

@Slf4j
@Service
public class AiClientServiceImpl implements AiClientService {

    @Value("${ai.openai.api-key}")
    private String apiKey;

    @Value("${ai.openai.model:gpt-4}")
    private String defaultModel;

    @Value("${ai.openai.temperature:0.7}")
    private Double defaultTemperature;

    @Value("${ai.openai.max-tokens:2000}")
    private Integer defaultMaxTokens;

    private final Random random = new Random();

    @Override
    public String generateText(String prompt, String model, Double temperature, Integer maxTokens) {
        // Mock implementation - in production, this would call OpenAI API
        log.info("Generating text with model: {}, prompt length: {}", model != null ? model : defaultModel, prompt.length());
        
        // Simulate AI response
        return "AI-generated response for: " + prompt.substring(0, Math.min(50, prompt.length())) + "...";
    }

    @Override
    public Double analyzeSentiment(String text) {
        // Mock sentiment analysis - returns score between -1 (very negative) and 1 (very positive)
        log.info("Analyzing sentiment for text length: {}", text.length());
        
        // Simple mock: analyze text length and keywords
        double baseScore = 0.0;
        String lowerText = text.toLowerCase();
        
        if (lowerText.contains("great") || lowerText.contains("excellent") || lowerText.contains("thank")) {
            baseScore += 0.5;
        }
        if (lowerText.contains("bad") || lowerText.contains("terrible") || lowerText.contains("disappointed")) {
            baseScore -= 0.5;
        }
        if (lowerText.contains("urgent") || lowerText.contains("problem") || lowerText.contains("issue")) {
            baseScore -= 0.3;
        }
        
        // Add some randomness
        baseScore += (random.nextDouble() - 0.5) * 0.2;
        
        return Math.max(-1.0, Math.min(1.0, baseScore));
    }

    @Override
    public Double calculateScore(String context, String criteria) {
        // Mock scoring - returns score between 0 and 100
        log.info("Calculating score for context length: {}", context.length());
        
        // Simple mock scoring based on context length and keywords
        double score = 50.0; // Base score
        
        String lowerContext = context.toLowerCase();
        if (lowerContext.contains("qualified") || lowerContext.contains("interested")) {
            score += 20;
        }
        if (lowerContext.contains("budget") || lowerContext.contains("decision")) {
            score += 15;
        }
        if (lowerContext.contains("urgent") || lowerContext.contains("immediate")) {
            score += 10;
        }
        
        // Add randomness
        score += (random.nextDouble() - 0.5) * 10;
        
        return Math.max(0.0, Math.min(100.0, score));
    }

    @Override
    public String generateReply(String context, String tone, Integer maxLength) {
        // Mock auto-reply generation
        log.info("Generating reply with tone: {}, max length: {}", tone, maxLength);
        
        String baseReply = "Thank you for contacting us. We appreciate your inquiry and will get back to you soon.";
        
        if ("friendly".equalsIgnoreCase(tone)) {
            baseReply = "Hi! Thanks for reaching out. We're here to help and will respond shortly.";
        } else if ("formal".equalsIgnoreCase(tone)) {
            baseReply = "Dear Customer, We acknowledge receipt of your inquiry and will respond at our earliest convenience.";
        }
        
        if (maxLength != null && baseReply.length() > maxLength) {
            baseReply = baseReply.substring(0, maxLength - 3) + "...";
        }
        
        return baseReply;
    }

    @Override
    public String detectFraud(String context, String entityType) {
        // Mock fraud detection
        log.info("Detecting fraud for entity type: {}", entityType);
        
        // Simple mock: check for suspicious patterns
        String lowerContext = context.toLowerCase();
        if (lowerContext.contains("urgent") && lowerContext.contains("payment")) {
            return "HIGH_RISK";
        }
        if (lowerContext.contains("free") && lowerContext.contains("trial")) {
            return "MEDIUM_RISK";
        }
        
        return "LOW_RISK";
    }
}

