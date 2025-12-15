package com.offket.aiservice.service;

public interface AiClientService {
    String generateText(String prompt, String model, Double temperature, Integer maxTokens);
    Double analyzeSentiment(String text);
    Double calculateScore(String context, String criteria);
    String generateReply(String context, String tone, Integer maxLength);
    String detectFraud(String context, String entityType);
}

