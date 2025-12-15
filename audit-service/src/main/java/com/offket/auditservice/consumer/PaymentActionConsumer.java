package com.offket.auditservice.consumer;

import com.offket.auditservice.dto.PaymentActionLogRequest;
import com.offket.auditservice.service.PaymentActionLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentActionConsumer {

    private final PaymentActionLogService paymentActionLogService;

    @KafkaListener(topics = "${kafka.topics.payment-action}", groupId = "audit-service-group")
    public void consumePaymentAction(Map<String, Object> event) {
        try {
            log.debug("Received payment action event: {}", event);
            
            PaymentActionLogRequest request = PaymentActionLogRequest.builder()
                    .userId(event.get("userId") != null ? Long.valueOf(event.get("userId").toString()) : null)
                    .username((String) event.get("username"))
                    .actionType((String) event.get("actionType"))
                    .transactionId((String) event.get("transactionId"))
                    .paymentMethod((String) event.get("paymentMethod"))
                    .amount(event.get("amount") != null ? new BigDecimal(event.get("amount").toString()) : null)
                    .currency((String) event.get("currency"))
                    .status((String) event.get("status"))
                    .description((String) event.get("description"))
                    .paymentGateway((String) event.get("paymentGateway"))
                    .gatewayTransactionId((String) event.get("gatewayTransactionId"))
                    .ipAddress((String) event.get("ipAddress"))
                    .billingAddress((Map<String, Object>) event.get("billingAddress"))
                    .organizationId(event.get("organizationId") != null ? Long.valueOf(event.get("organizationId").toString()) : null)
                    .relatedEntityType((String) event.get("relatedEntityType"))
                    .relatedEntityId(event.get("relatedEntityId") != null ? Long.valueOf(event.get("relatedEntityId").toString()) : null)
                    .failureReason((String) event.get("failureReason"))
                    .isFraudulent(event.get("isFraudulent") != null ? Boolean.valueOf(event.get("isFraudulent").toString()) : false)
                    .fraudScore(event.get("fraudScore") != null ? Double.valueOf(event.get("fraudScore").toString()) : null)
                    .metadata((Map<String, Object>) event.get("metadata"))
                    .build();

            paymentActionLogService.logPaymentAction(request);
        } catch (Exception e) {
            log.error("Error processing payment action event", e);
        }
    }
}

