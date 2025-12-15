package com.offket.auditservice.controller;

import com.offket.auditservice.dto.PaymentActionLogRequest;
import com.offket.auditservice.dto.PaymentActionLogResponse;
import com.offket.auditservice.service.PaymentActionLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Tag(name = "Payment Action Logs", description = "Payment action tracking APIs")
@RestController
@RequestMapping("/api/audit/payment-actions")
@RequiredArgsConstructor
public class PaymentActionLogController {

    private final PaymentActionLogService paymentActionLogService;

    @Operation(summary = "Log payment action")
    @PostMapping
    public ResponseEntity<PaymentActionLogResponse> logPaymentAction(@RequestBody PaymentActionLogRequest request) {
        PaymentActionLogResponse response = paymentActionLogService.logPaymentAction(request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get payment action log by ID")
    @GetMapping("/{id}")
    public ResponseEntity<PaymentActionLogResponse> getPaymentActionLog(@PathVariable Long id) {
        PaymentActionLogResponse response = paymentActionLogService.getPaymentActionLog(id);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get payment by transaction ID")
    @GetMapping("/transaction/{transactionId}")
    public ResponseEntity<PaymentActionLogResponse> getPaymentByTransactionId(@PathVariable String transactionId) {
        PaymentActionLogResponse response = paymentActionLogService.getPaymentByTransactionId(transactionId);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get payment actions")
    @GetMapping
    public ResponseEntity<Page<PaymentActionLogResponse>> getPaymentActions(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String actionType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate,
            @RequestParam(required = false) Long organizationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<PaymentActionLogResponse> response = paymentActionLogService.getPaymentActions(
                userId, actionType, status, startDate, endDate, organizationId, pageable);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get fraudulent payments")
    @GetMapping("/fraudulent")
    public ResponseEntity<List<PaymentActionLogResponse>> getFraudulentPayments() {
        List<PaymentActionLogResponse> response = paymentActionLogService.getFraudulentPayments();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get total amount by date range")
    @GetMapping("/total-amount")
    public ResponseEntity<BigDecimal> getTotalAmountByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate) {
        BigDecimal total = paymentActionLogService.getTotalAmountByDateRange(startDate, endDate);
        return ResponseEntity.ok(total);
    }
}

