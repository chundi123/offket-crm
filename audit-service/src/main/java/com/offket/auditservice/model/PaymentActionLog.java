package com.offket.auditservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "payment_action_logs", indexes = {
    @Index(name = "idx_payment_action_user", columnList = "userId"),
    @Index(name = "idx_payment_action_type", columnList = "actionType"),
    @Index(name = "idx_payment_action_status", columnList = "status"),
    @Index(name = "idx_payment_action_created", columnList = "createdAt"),
    @Index(name = "idx_payment_action_transaction", columnList = "transactionId")
})
public class PaymentActionLog extends BaseEntity {

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "username")
    private String username;

    @Column(name = "action_type", nullable = false)
    private String actionType; // PAYMENT_INITIATED, PAYMENT_COMPLETED, PAYMENT_FAILED, REFUND, CHARGEBACK, etc.

    @Column(name = "transaction_id", nullable = false, unique = true)
    private String transactionId;

    @Column(name = "payment_method")
    private String paymentMethod; // CREDIT_CARD, DEBIT_CARD, PAYPAL, BANK_TRANSFER, etc.

    @Column(name = "amount", nullable = false)
    private BigDecimal amount;

    @Column(name = "currency", nullable = false)
    @Builder.Default
    private String currency = "USD";

    @Column(name = "status", nullable = false)
    private String status; // PENDING, COMPLETED, FAILED, REFUNDED, CANCELLED

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "payment_gateway")
    private String paymentGateway; // STRIPE, PAYPAL, SQUARE, etc.

    @Column(name = "gateway_transaction_id")
    private String gatewayTransactionId;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "billing_address", columnDefinition = "JSON")
    private String billingAddress;

    @Column(name = "organization_id")
    private Long organizationId;

    @Column(name = "related_entity_type")
    private String relatedEntityType; // DEAL, SUBSCRIPTION, INVOICE, etc.

    @Column(name = "related_entity_id")
    private Long relatedEntityId;

    @Column(name = "failure_reason", columnDefinition = "TEXT")
    private String failureReason;

    @Column(name = "is_fraudulent")
    @Builder.Default
    private Boolean isFraudulent = false;

    @Column(name = "fraud_score")
    private Double fraudScore;

    @Column(name = "metadata", columnDefinition = "JSON")
    private String metadata; // Additional metadata
}

