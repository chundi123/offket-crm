package com.offket.auditservice.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.auditservice.dto.PaymentActionLogRequest;
import com.offket.auditservice.dto.PaymentActionLogResponse;
import com.offket.auditservice.model.PaymentActionLog;
import com.offket.auditservice.repository.PaymentActionLogRepository;
import com.offket.auditservice.service.PaymentActionLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentActionLogServiceImpl implements PaymentActionLogService {

    private final PaymentActionLogRepository paymentActionLogRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public PaymentActionLogResponse logPaymentAction(PaymentActionLogRequest request) {
        log.info("Logging payment action: transactionId={}, actionType={}, amount={}", request.getTransactionId(), request.getActionType(), request.getAmount());

        PaymentActionLog paymentActionLog = PaymentActionLog.builder()
                .userId(request.getUserId())
                .username(request.getUsername())
                .actionType(request.getActionType())
                .transactionId(request.getTransactionId())
                .paymentMethod(request.getPaymentMethod())
                .amount(request.getAmount())
                .currency(request.getCurrency() != null ? request.getCurrency() : "USD")
                .status(request.getStatus())
                .description(request.getDescription())
                .paymentGateway(request.getPaymentGateway())
                .gatewayTransactionId(request.getGatewayTransactionId())
                .ipAddress(request.getIpAddress())
                .organizationId(request.getOrganizationId())
                .relatedEntityType(request.getRelatedEntityType())
                .relatedEntityId(request.getRelatedEntityId())
                .failureReason(request.getFailureReason())
                .isFraudulent(request.getIsFraudulent() != null ? request.getIsFraudulent() : false)
                .fraudScore(request.getFraudScore())
                .build();

        if (request.getBillingAddress() != null) {
            try {
                paymentActionLog.setBillingAddress(objectMapper.writeValueAsString(request.getBillingAddress()));
            } catch (Exception e) {
                log.error("Error serializing billing address", e);
            }
        }

        if (request.getMetadata() != null) {
            try {
                paymentActionLog.setMetadata(objectMapper.writeValueAsString(request.getMetadata()));
            } catch (Exception e) {
                log.error("Error serializing metadata", e);
            }
        }

        paymentActionLog = paymentActionLogRepository.save(paymentActionLog);

        return mapToResponse(paymentActionLog);
    }

    @Override
    public PaymentActionLogResponse getPaymentActionLog(Long id) {
        PaymentActionLog paymentActionLog = paymentActionLogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment action log not found: " + id));
        return mapToResponse(paymentActionLog);
    }

    @Override
    public PaymentActionLogResponse getPaymentByTransactionId(String transactionId) {
        PaymentActionLog paymentActionLog = paymentActionLogRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new RuntimeException("Payment action log not found for transaction: " + transactionId));
        return mapToResponse(paymentActionLog);
    }

    @Override
    public Page<PaymentActionLogResponse> getPaymentActions(Long userId, String actionType, String status, Instant startDate, Instant endDate, Long organizationId, Pageable pageable) {
        Page<PaymentActionLog> logs = paymentActionLogRepository.searchPaymentActions(
                userId, actionType, status, startDate, endDate, organizationId, pageable
        );
        return logs.map(this::mapToResponse);
    }

    @Override
    public List<PaymentActionLogResponse> getFraudulentPayments() {
        List<PaymentActionLog> logs = paymentActionLogRepository.findFraudulentPayments();
        return logs.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public BigDecimal getTotalAmountByDateRange(Instant startDate, Instant endDate) {
        BigDecimal total = paymentActionLogRepository.getTotalAmountByDateRange(startDate, endDate);
        return total != null ? total : BigDecimal.ZERO;
    }

    private PaymentActionLogResponse mapToResponse(PaymentActionLog paymentActionLog) {
        Map<String, Object> billingAddress = null;
        if (paymentActionLog.getBillingAddress() != null) {
            try {
                billingAddress = objectMapper.readValue(paymentActionLog.getBillingAddress(), new TypeReference<Map<String, Object>>() {});
            } catch (Exception e) {
                log.error("Error parsing billing address", e);
            }
        }

        Map<String, Object> metadata = null;
        if (paymentActionLog.getMetadata() != null) {
            try {
                metadata = objectMapper.readValue(paymentActionLog.getMetadata(), new TypeReference<Map<String, Object>>() {});
            } catch (Exception e) {
                log.error("Error parsing metadata", e);
            }
        }

        return PaymentActionLogResponse.builder()
                .id(paymentActionLog.getId())
                .userId(paymentActionLog.getUserId())
                .username(paymentActionLog.getUsername())
                .actionType(paymentActionLog.getActionType())
                .transactionId(paymentActionLog.getTransactionId())
                .paymentMethod(paymentActionLog.getPaymentMethod())
                .amount(paymentActionLog.getAmount())
                .currency(paymentActionLog.getCurrency())
                .status(paymentActionLog.getStatus())
                .description(paymentActionLog.getDescription())
                .paymentGateway(paymentActionLog.getPaymentGateway())
                .gatewayTransactionId(paymentActionLog.getGatewayTransactionId())
                .ipAddress(paymentActionLog.getIpAddress())
                .billingAddress(billingAddress)
                .organizationId(paymentActionLog.getOrganizationId())
                .relatedEntityType(paymentActionLog.getRelatedEntityType())
                .relatedEntityId(paymentActionLog.getRelatedEntityId())
                .failureReason(paymentActionLog.getFailureReason())
                .isFraudulent(paymentActionLog.getIsFraudulent())
                .fraudScore(paymentActionLog.getFraudScore())
                .metadata(metadata)
                .createdAt(paymentActionLog.getCreatedAt())
                .build();
    }
}

