package com.offket.crm.dto.messaging;

import com.offket.crm.model.MessageStatus;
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
public class SendMessageResponse {
    private Long deliveryId;
    private String providerMessageId; // External provider's message ID
    private MessageStatus status;
    private String errorMessage;
    private BigDecimal cost;
    private LocalDateTime sentAt;
}

