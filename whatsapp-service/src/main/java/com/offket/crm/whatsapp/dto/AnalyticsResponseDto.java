package com.offket.crm.whatsapp.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class AnalyticsResponseDto {
    private LocalDate startDate;
    private LocalDate endDate;
    private Long organizationId;
    
    // Message Statistics
    private Integer totalMessagesSent;
    private Integer totalMessagesDelivered;
    private Integer totalMessagesRead;
    private Integer totalMessagesFailed;
    private Integer totalMessagesRejected;
    
    // Template Statistics
    private Integer totalTemplateMessagesSent;
    private Integer totalTemplateMessagesDelivered;
    private Integer totalTemplateMessagesRead;
    
    // Conversation Statistics
    private Integer totalConversationsStarted;
    private Integer totalConversationsClosed;
    private Integer activeConversations;
    
    // Response Statistics
    private Double avgResponseTimeSeconds;
    private Double firstResponseTimeSeconds;
    
    // Cost Statistics
    private BigDecimal totalCost;
    private BigDecimal costPerMessage;
    
    // Engagement Rates
    private BigDecimal deliveryRate;
    private BigDecimal readRate;
    private BigDecimal responseRate;
    
    // Daily breakdown
    private List<DailyAnalyticsDto> dailyBreakdown;
}

