package com.offket.auditservice.service;

import com.offket.auditservice.dto.PaymentActionLogRequest;
import com.offket.auditservice.dto.PaymentActionLogResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public interface PaymentActionLogService {
    PaymentActionLogResponse logPaymentAction(PaymentActionLogRequest request);
    PaymentActionLogResponse getPaymentActionLog(Long id);
    PaymentActionLogResponse getPaymentByTransactionId(String transactionId);
    Page<PaymentActionLogResponse> getPaymentActions(Long userId, String actionType, String status, Instant startDate, Instant endDate, Long organizationId, Pageable pageable);
    List<PaymentActionLogResponse> getFraudulentPayments();
    BigDecimal getTotalAmountByDateRange(Instant startDate, Instant endDate);
}

