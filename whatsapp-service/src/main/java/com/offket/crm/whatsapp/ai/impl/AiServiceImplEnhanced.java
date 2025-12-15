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
public class AiServiceImplEnhanced implements AiService {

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

        // Sales-related keywords
        if (lowerContent.contains("buy") || lowerContent.contains("price") || 
            lowerContent.contains("cost") || lowerContent.contains("product") ||
            lowerContent.contains("order") || lowerContent.contains("purchase") ||
            lowerContent.contains("quote") || lowerContent.contains("catalog") ||
            lowerContent.contains("demo") || lowerContent.contains("trial")) {
            return "SALES";
        } 
        // Support-related keywords
        else if (lowerContent.contains("help") || lowerContent.contains("issue") || 
                 lowerContent.contains("problem") || lowerContent.contains("support") ||
                 lowerContent.contains("error") || lowerContent.contains("bug") ||
                 lowerContent.contains("broken") || lowerContent.contains("not working") ||
                 lowerContent.contains("trouble") || lowerContent.contains("fix")) {
            return "SUPPORT";
        } 
        // Payment-related keywords
        else if (lowerContent.contains("pay") || lowerContent.contains("payment") || 
                 lowerContent.contains("bill") || lowerContent.contains("invoice") ||
                 lowerContent.contains("charge") || lowerContent.contains("refund") ||
                 lowerContent.contains("credit card") || lowerContent.contains("bank") ||
                 lowerContent.contains("balance") || lowerContent.contains("due")) {
            return "PAYMENT";
        } 
        // General inquiries
        else {
            return "GENERAL";
        }
    }

    @Override
    public double qualifyLeadFromChat(String chatContent) {
        String lowerContent = chatContent.toLowerCase();
        int score = 0;

        // Strong interest indicators (+30)
        if (lowerContent.contains("interested") || lowerContent.contains("want") || 
            lowerContent.contains("need") || lowerContent.contains("buy") ||
            lowerContent.contains("ready") || lowerContent.contains("sign up")) {
            score += 30;
        }

        // Budget/timing indicators (+25)
        if (lowerContent.contains("budget") || lowerContent.contains("price") || 
            lowerContent.contains("$") || lowerContent.contains("cost") ||
            lowerContent.contains("when") || lowerContent.contains("timeline") ||
            lowerContent.contains("asap") || lowerContent.contains("urgent") ||
            lowerContent.contains("today") || lowerContent.contains("tomorrow")) {
            score += 25;
        }

        // Decision maker indicators (+20)
        if (lowerContent.contains("manager") || lowerContent.contains("director") || 
            lowerContent.contains("decision") || lowerContent.contains("approve") ||
            lowerContent.contains("authority") || lowerContent.contains("boss")) {
            score += 20;
        }

        // Company/industry information (+15)
        if (lowerContent.contains("company") || lowerContent.contains("business") || 
            lowerContent.contains("industry") || lowerContent.contains("team") ||
            lowerContent.contains("employees") || lowerContent.contains("size")) {
            score += 15;
        }

        // Contact information sharing (+10)
        if (lowerContent.contains("email") || lowerContent.contains("phone") || 
            lowerContent.contains("contact") || lowerContent.contains("call me") ||
            lowerContent.contains("schedule") || lowerContent.contains("meeting")) {
            score += 10;
        }

        // Normalize score to 0-100 range
        return Math.min(score, 100) / 100.0;
    }

    @Override
    public String analyzeSentiment(String messageContent) {
        String lowerContent = messageContent.toLowerCase();

        // Positive sentiment keywords
        String[] positiveWords = {"good", "great", "excellent", "amazing", "wonderful", 
                                  "fantastic", "love", "happy", "pleased", "satisfied",
                                  "awesome", "brilliant", "perfect", "outstanding", "superb",
                                  "terrific", "fabulous", "incredible", "delighted", "impressed"};
        
        // Negative sentiment keywords
        String[] negativeWords = {"bad", "terrible", "awful", "horrible", "hate", 
                                  "angry", "frustrated", "disappointed", "annoyed", "upset",
                                  "worst", "disgusting", "ridiculous", "useless", "pathetic",
                                  "awful", "dreadful", "inferior", "unacceptable", "furious"};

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
        if (chatContent == null || chatContent.trim().isEmpty()) {
            return "No conversation history";
        }

        String[] sentences = chatContent.split("[.!?]+");
        if (sentences.length <= 2) {
            return chatContent.trim(); // Short chat, return as-is
        }

        // Return first and last sentences as summary
        String firstSentence = sentences[0].trim();
        String lastSentence = sentences[sentences.length - 1].trim();
        
        if (firstSentence.equals(lastSentence)) {
            return firstSentence;
        }
        
        return firstSentence + "... " + lastSentence;
    }

    private List<String> generateContextualReplies(String messageContent, String context) {
        List<String> replies = new ArrayList<>();
        String lowerContent = messageContent.toLowerCase();

        if ("SALES".equals(context) || 
            lowerContent.contains("product") || 
            lowerContent.contains("buy") || 
            lowerContent.contains("price")) {
            
            replies.addAll(Arrays.asList(
                "Thanks for your interest! Can you tell me more about what you're looking for?",
                "I'd be happy to help. Which product interests you the most?",
                "We have great offers right now. Would you like me to send you our catalog?",
                "When would be a good time to discuss your requirements?",
                "Can you share your budget range so I can suggest suitable options?"
            ));
        } else if ("SUPPORT".equals(context) || 
                   lowerContent.contains("help") || 
                   lowerContent.contains("issue") || 
                   lowerContent.contains("problem")) {
            
            replies.addAll(Arrays.asList(
                "I'm here to help! Can you describe the issue you're experiencing?",
                "Sorry to hear you're having trouble. What seems to be the problem?",
                "Let me assist you with that. Can you provide more details?",
                "I can help troubleshoot this for you. What device/browser are you using?",
                "Have you tried restarting the application? Sometimes that resolves the issue."
            ));
        } else if ("PAYMENT".equals(context) || 
                   lowerContent.contains("payment") || 
                   lowerContent.contains("bill") || 
                   lowerContent.contains("invoice")) {
            
            replies.addAll(Arrays.asList(
                "Regarding your payment, I can help with that. What do you need to know?",
                "I can check your payment status. Can you provide your invoice number?",
                "Payments can be made through our secure portal. Would you like the link?",
                "When did you make the payment? I can check its status for you.",
                "Is there an issue with your payment method? I can help resolve it."
            ));
        } else {
            // General replies
            replies.addAll(Arrays.asList(
                "Thanks for your message!",
                "I'll get back to you shortly.",
                "How can I assist you today?",
                "I'm here to help. What can I do for you?",
                "Thank you for reaching out. How may I help you?"
            ));
        }

        // Return 1-3 random replies
        int count = 1 + random.nextInt(Math.min(3, replies.size()));
        return replies.subList(0, count);
    }

    // Enhanced method for generating personalized replies based on customer history
    public List<String> generatePersonalizedReplies(String customerName, String messageContent, String context, int interactionCount) {
        List<String> replies = new ArrayList<>();
        
        // Personalize based on interaction count
        if (interactionCount == 0) {
            replies.add("Hi " + customerName + ", thanks for contacting us! How can I help you today?");
        } else if (interactionCount < 5) {
            replies.add("Hello again " + customerName + "! How can I assist you?");
        } else {
            replies.add("Welcome back " + customerName + "! Great to hear from you again.");
        }
        
        // Add context-specific suggestions
        replies.addAll(generateContextualReplies(messageContent, context));
        
        // Return 2-4 replies
        int count = 2 + random.nextInt(Math.min(2, replies.size() - 1));
        return replies.subList(0, count);
    }
}