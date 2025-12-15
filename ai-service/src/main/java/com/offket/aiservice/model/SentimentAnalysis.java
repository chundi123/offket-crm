package com.offket.aiservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "sentiment_analyses", indexes = {
    @Index(name = "idx_sentiment_ticket_id", columnList = "ticketId"),
    @Index(name = "idx_sentiment_type", columnList = "sentimentType"),
    @Index(name = "idx_sentiment_score", columnList = "sentimentScore")
})
public class SentimentAnalysis extends BaseEntity {

    @Column(name = "ticket_id")
    private Long ticketId;

    @Column(name = "comment_id")
    private Long commentId;

    @Column(name = "text_analyzed", columnDefinition = "TEXT", nullable = false)
    private String textAnalyzed;

    @Enumerated(EnumType.STRING)
    @Column(name = "sentiment_type", nullable = false)
    private SentimentType sentimentType;

    @Column(name = "sentiment_score", nullable = false)
    private Double sentimentScore; // -1 to 1

    @Column(name = "positive_score")
    private Double positiveScore; // 0-1

    @Column(name = "neutral_score")
    private Double neutralScore; // 0-1

    @Column(name = "negative_score")
    private Double negativeScore; // 0-1

    @Column(columnDefinition = "JSON")
    private String keywords; // JSON array of keywords

    @Column(columnDefinition = "TEXT")
    private String summary; // AI-generated summary

    @Column(name = "model_version")
    private String modelVersion;

    @Column(name = "confidence_score")
    private Double confidenceScore; // 0-1
}

