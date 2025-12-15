package com.offket.auditservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentActionLogResponse {
    private Long id;
    private Long userId;
    private String username;
    private String actionType;
    private String transactionId;
    private String paymentMethod;
    private BigDecimal amount;
    private String currency;
    private String status;
    private String description;
    private String paymentGateway;
    private String gatewayTransactionId;
    private String ipAddress;
    private Map<String, Object> billingAddress;
    private Long organizationId;
    private String relatedEntityType;
    private Long relatedEntityId;
    private String failureReason;
    private Boolean isFraudulent;
    private Double fraudScore;
    private Map<String, Object> metadata;
    private Instant createdAt;
}

