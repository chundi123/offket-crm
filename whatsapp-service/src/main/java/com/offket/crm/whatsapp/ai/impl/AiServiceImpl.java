package com.offket.crm.whatsapp.ai.impl;

import com.offket.crm.whatsapp.ai.AiService;
import com.offket.crm.whatsapp.dto.AiSmartReplyRequestDto;
import com.offket.crm.whatsapp.dto.AiSmartReplyResponseDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

@Service
public class AiServiceImpl implements AiService {

    private final Random random = new Random();

    @Override
    public AiSmartReplyResponseDto generateSmartReply(AiSmartReplyRequestDto requestDto) {
        AiSmartReplyResponseDto response = new AiSmartReplyResponseDto();
        response.setMessageId(requestDto.getMessageId());

        // Generate context-aware replies
        List<String> suggestedReplies = generateContextualReplies(
            requestDto.getMessageContent(), 
            requestDto.getContext()
        );
        response.setSuggestedReplies(suggestedReplies);

        // Auto-tag message
        response.setSuggestedCategory(autoTagMessage(requestDto.getMessageContent()));

        // Lead qualification
        response.setLeadQualificationScore(qualifyLeadFromChat(requestDto.getMessageContent()));

        // Sentiment analysis
        response.setSentiment(analyzeSentiment(requestDto.getMessageContent()));

        // Chat summary
        response.setChatSummary(generateChatSummary(String.join("\n", requestDto.getChatHistory())));

        return response;
    }

    @Override
    public String autoTagMessage(String messageContent) {
        String lowerContent = messageContent.toLowerCase();

        if (lowerContent.contains("buy") || lowerContent.contains("price") || 
            lowerContent.contains("cost") || lowerContent.contains("product")) {
            return "SALES";
        } else if (lowerContent.contains("help") || lowerContent.contains("issue") || 
                   lowerContent.contains("problem") || lowerContent.contains("support")) {
            return "SUPPORT";
        } else if (lowerContent.contains("pay") || lowerContent.contains("payment") || 
                   lowerContent.contains("bill") || lowerContent.contains("invoice")) {
            return "PAYMENT";
        } else {
            return "GENERAL";
        }
    }

    @Override
    public double qualifyLeadFromChat(String chatContent) {
        String lowerContent = chatContent.toLowerCase();
        int score = 0;

        // Keywords that indicate high interest
        if (lowerContent.contains("interested") || lowerContent.contains("want") || 
            lowerContent.contains("need") || lowerContent.contains("buy")) {
            score += 30;
        }

        // Budget indicators
        if (lowerContent.contains("budget") || lowerContent.contains("price") || 
            lowerContent.contains("$") || lowerContent.contains("cost")) {
            score += 25;
        }

        // Timeline indicators
        if (lowerContent.contains("asap") || lowerContent.contains("urgent") || 
            lowerContent.contains("today") || lowerContent.contains("tomorrow")) {
            score += 20;
        }

        // Authority indicators
        if (lowerContent.contains("manager") || lowerContent.contains("director") || 
            lowerContent.contains("decision") || lowerContent.contains("approve")) {
            score += 15;
        }

        // Normalize score to 0-100 range
        return Math.min(score, 100) / 100.0;
    }

    @Override
    public String analyzeSentiment(String messageContent) {
        String lowerContent = messageContent.toLowerCase();

        // Positive sentiment keywords
        String[] positiveWords = {"good", "great", "excellent", "amazing", "wonderful", 
                                  "fantastic", "love", "happy", "pleased", "satisfied"};
        
        // Negative sentiment keywords
        String[] negativeWords = {"bad", "terrible", "awful", "horrible", "hate", 
                                  "angry", "frustrated", "disappointed", "annoyed", "upset"};

        int positiveCount = 0;
        int negativeCount = 0;

        for (String word : positiveWords) {
            if (lowerContent.contains(word)) {
                positiveCount++;
            }
        }

        for (String word : negativeWords) {
            if (lowerContent.contains(word)) {
                negativeCount++;
            }
        }

        if (positiveCount > negativeCount) {
            return "POSITIVE";
        } else if (negativeCount > positiveCount) {
            return "NEGATIVE";
        } else {
            return "NEUTRAL";
        }
    }

    @Override
    public String generateChatSummary(String chatContent) {
        // Simple heuristic-based summary
        String[] sentences = chatContent.split("[.!?]+");
        if (sentences.length <= 2) {
            return chatContent; // Short chat, return as-is
        }

        // Return first and last sentences as summary
        return sentences[0].trim() + "... " + sentences[sentences.length - 1].trim();
    }

    private List<String> generateContextualReplies(String messageContent, String context) {
        List<String> replies = new ArrayList<>();

        if ("SALES".equals(context) || messageContent.toLowerCase().contains("product")) {
            replies.addAll(Arrays.asList(
                "Thanks for your interest! Can you tell me more about what you're looking for?",
                "I'd be happy to help. Which product interests you the most?",
                "We have great offers right now. Would you like me to send you our catalog?"
            ));
        } else if ("SUPPORT".equals(context) || messageContent.toLowerCase().contains("help")) {
            replies.addAll(Arrays.asList(
                "I'm here to help! Can you describe the issue you're experiencing?",
                "Sorry to hear you're having trouble. What seems to be the problem?",
                "Let me assist you with that. Can you provide more details?"
            ));
        } else if ("PAYMENT".equals(context) || messageContent.toLowerCase().contains("payment")) {
            replies.addAll(Arrays.asList(
                "Regarding your payment, I can help with that. What do you need to know?",
                "I can check your payment status. Can you provide your invoice number?",
                "Payments can be made through our secure portal. Would you like the link?"
            ));
        } else {
            // General replies
            replies.addAll(Arrays.asList(
                "Thanks for your message!",
                "I'll get back to you shortly.",
                "How can I assist you today?"
            ));
        }

        // Return 1-3 random replies
        int count = 1 + random.nextInt(Math.min(3, replies.size()));
        return replies.subList(0, count);
    }
}