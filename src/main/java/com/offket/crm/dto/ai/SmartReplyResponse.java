package com.offket.crm.dto.ai;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SmartReplyResponse {
    private Long ticketId;
    private String primaryReply;
    private List<String> alternativeReplies;
    private String category;
    private boolean isUrgent;
    private double confidenceScore;
}