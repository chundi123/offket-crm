package com.offket.crm.dto.messaging;

import com.offket.crm.model.BulkMessageCampaign;
import com.offket.crm.model.MessageChannel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkMessageResponse {
    private Long campaignId;
    private String name;
    private String description;
    private MessageChannel channel;
    private BulkMessageCampaign.CampaignStatus status;
    private Integer totalRecipients;
    private Integer sentCount;
    private Integer deliveredCount;
    private Integer failedCount;
    private Integer readCount;
    private LocalDateTime scheduledAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private BigDecimal estimatedCost;
    private BigDecimal actualCost;
    private String errorMessage;
    private Double progressPercentage; // (sentCount / totalRecipients) * 100
}

