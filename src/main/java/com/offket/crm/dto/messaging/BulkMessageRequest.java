package com.offket.crm.dto.messaging;

import com.offket.crm.model.MessageChannel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkMessageRequest {
    private String name;
    private String description;
    private MessageChannel channel; // WHATSAPP, EMAIL, SMS
    private String messageContent;
    private String subject; // For email
    private Long templateId; // Optional template
    private Map<String, String> templateVariables; // For template rendering
    
    // Recipient options (choose one):
    private List<RecipientInfo> recipients; // Direct list
    private Map<String, Object> recipientFilters; // Filter by CRM criteria
    
    // Campaign settings
    private LocalDateTime scheduledAt; // Optional scheduling
    private Integer batchSize = 100; // Messages per batch
    private Integer delayBetweenBatches = 1000; // Milliseconds
    private Integer rateLimitPerMinute; // Optional rate limiting
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecipientInfo {
        private Long recipientId;
        private String recipientType; // LEAD, CONTACT, USER
        private String email;
        private String phone;
        private String name;
        private Map<String, String> customVariables; // For template personalization
    }
}

