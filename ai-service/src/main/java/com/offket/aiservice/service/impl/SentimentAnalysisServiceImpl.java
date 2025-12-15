package com.offket.aiservice.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.aiservice.dto.SentimentAnalysisRequest;
import com.offket.aiservice.dto.SentimentAnalysisResponse;
import com.offket.aiservice.model.SentimentAnalysis;
import com.offket.aiservice.model.SentimentType;
import com.offket.aiservice.repository.SentimentAnalysisRepository;
import com.offket.aiservice.service.AiClientService;
import com.offket.aiservice.service.SentimentAnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SentimentAnalysisServiceImpl implements SentimentAnalysisService {

    private final SentimentAnalysisRepository sentimentAnalysisRepository;
    private final AiClientService aiClientService;
    private final ObjectMapper objectMapper;

    @Value("${ai.sentiment-analysis.model-version:v1}")
    private String modelVersion;

    @Override
    @Transactional
    public SentimentAnalysisResponse analyzeSentiment(SentimentAnalysisRequest request) {
        log.info("Analyzing sentiment for ticket: {}, comment: {}", request.getTicketId(), request.getCommentId());

        String textToAnalyze = request.getText();
        if (textToAnalyze == null || textToAnalyze.trim().isEmpty()) {
            throw new RuntimeException("Text to analyze cannot be empty");
        }

        // Analyze sentiment using AI
        Double sentimentScore = aiClientService.analyzeSentiment(textToAnalyze);

        // Determine sentiment type
        SentimentType sentimentType = determineSentimentType(sentimentScore);

        // Calculate sentiment scores
        Double positiveScore = sentimentScore > 0 ? sentimentScore : 0.0;
        Double negativeScore = sentimentScore < 0 ? Math.abs(sentimentScore) : 0.0;
        Double neutralScore = 1.0 - Math.abs(sentimentScore);

        // Extract keywords
        List<String> keywords = extractKeywords(textToAnalyze);

        // Generate summary if requested
        String summary = null;
        if (Boolean.TRUE.equals(request.getIncludeSummary())) {
            String summaryPrompt = String.format(
                    "Summarize the sentiment and key points of this text: %s",
                    textToAnalyze.substring(0, Math.min(500, textToAnalyze.length()))
            );
            summary = aiClientService.generateText(summaryPrompt, null, 0.5, 100);
        }

        // Calculate confidence
        Double confidenceScore = calculateConfidence(textToAnalyze, sentimentScore);

        // Save analysis
        SentimentAnalysis analysis = SentimentAnalysis.builder()
                .ticketId(request.getTicketId())
                .commentId(request.getCommentId())
                .textAnalyzed(textToAnalyze)
                .sentimentType(sentimentType)
                .sentimentScore(sentimentScore)
                .positiveScore(positiveScore)
                .neutralScore(neutralScore)
                .negativeScore(negativeScore)
                .summary(summary)
                .confidenceScore(confidenceScore)
                .modelVersion(modelVersion)
                .build();

        try {
            analysis.setKeywords(objectMapper.writeValueAsString(keywords));
        } catch (Exception e) {
            log.error("Error serializing keywords", e);
        }

        analysis = sentimentAnalysisRepository.save(analysis);

        return mapToResponse(analysis);
    }

    @Override
    public SentimentAnalysisResponse getSentimentAnalysis(Long ticketId) {
        SentimentAnalysis analysis = sentimentAnalysisRepository.findByTicketId(ticketId)
                .orElseThrow(() -> new RuntimeException("Sentiment analysis not found for ticket: " + ticketId));
        return mapToResponse(analysis);
    }

    private SentimentType determineSentimentType(Double sentimentScore) {
        if (sentimentScore >= 0.7) {
            return SentimentType.VERY_POSITIVE;
        } else if (sentimentScore >= 0.3) {
            return SentimentType.POSITIVE;
        } else if (sentimentScore <= -0.7) {
            return SentimentType.VERY_NEGATIVE;
        } else if (sentimentScore <= -0.3) {
            return SentimentType.NEGATIVE;
        } else {
            return SentimentType.NEUTRAL;
        }
    }

    private List<String> extractKeywords(String text) {
        // Simple keyword extraction - in production, use NLP library
        List<String> keywords = new ArrayList<>();
        String[] words = text.toLowerCase().split("\\s+");
        for (String word : words) {
            if (word.length() > 4 && !isStopWord(word)) {
                keywords.add(word);
            }
            if (keywords.size() >= 10) break;
        }
        return keywords;
    }

    private boolean isStopWord(String word) {
        String[] stopWords = {"the", "and", "for", "are", "but", "not", "you", "all", "can", "her", "was", "one", "our", "out", "day", "get", "has", "him", "his", "how", "its", "may", "new", "now", "old", "see", "two", "who", "way", "use", "her", "she", "him", "his", "its", "our", "out", "day", "get", "has", "him", "his", "how"};
        for (String stopWord : stopWords) {
            if (word.equals(stopWord)) {
                return true;
            }
        }
        return false;
    }

    private Double calculateConfidence(String text, Double sentimentScore) {
        // Confidence based on text length and sentiment score magnitude
        double lengthFactor = Math.min(1.0, text.length() / 100.0);
        double magnitudeFactor = Math.abs(sentimentScore);
        return (lengthFactor + magnitudeFactor) / 2.0;
    }

    private SentimentAnalysisResponse mapToResponse(SentimentAnalysis analysis) {
        List<String> keywords = new ArrayList<>();
        if (analysis.getKeywords() != null) {
            try {
                keywords = objectMapper.readValue(analysis.getKeywords(), new TypeReference<List<String>>() {});
            } catch (Exception e) {
                log.error("Error parsing keywords", e);
            }
        }

        return SentimentAnalysisResponse.builder()
                .id(analysis.getId())
                .ticketId(analysis.getTicketId())
                .commentId(analysis.getCommentId())
                .textAnalyzed(analysis.getTextAnalyzed())
                .sentimentType(analysis.getSentimentType())
                .sentimentScore(analysis.getSentimentScore())
                .positiveScore(analysis.getPositiveScore())
                .neutralScore(analysis.getNeutralScore())
                .negativeScore(analysis.getNegativeScore())
                .keywords(keywords)
                .summary(analysis.getSummary())
                .modelVersion(analysis.getModelVersion())
                .confidenceScore(analysis.getConfidenceScore())
                .createdAt(analysis.getCreatedAt())
                .build();
    }
}

