package com.offket.auditservice.repository;

import com.offket.auditservice.model.PaymentActionLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentActionLogRepository extends JpaRepository<PaymentActionLog, Long> {

    Optional<PaymentActionLog> findByTransactionId(String transactionId);

    Page<PaymentActionLog> findByUserId(Long userId, Pageable pageable);

    Page<PaymentActionLog> findByActionType(String actionType, Pageable pageable);

    Page<PaymentActionLog> findByStatus(String status, Pageable pageable);

    Page<PaymentActionLog> findByPaymentGateway(String paymentGateway, Pageable pageable);

    @Query("SELECT pal FROM PaymentActionLog pal WHERE pal.isFraudulent = true")
    List<PaymentActionLog> findFraudulentPayments();

    @Query("SELECT pal FROM PaymentActionLog pal WHERE " +
           "(:userId IS NULL OR pal.userId = :userId) AND " +
           "(:actionType IS NULL OR pal.actionType = :actionType) AND " +
           "(:status IS NULL OR pal.status = :status) AND " +
           "(:startDate IS NULL OR pal.createdAt >= :startDate) AND " +
           "(:endDate IS NULL OR pal.createdAt <= :endDate) AND " +
           "(:organizationId IS NULL OR pal.organizationId = :organizationId)")
    Page<PaymentActionLog> searchPaymentActions(
            @Param("userId") Long userId,
            @Param("actionType") String actionType,
            @Param("status") String status,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate,
            @Param("organizationId") Long organizationId,
            Pageable pageable
    );

    @Query("SELECT SUM(pal.amount) FROM PaymentActionLog pal WHERE pal.status = 'COMPLETED' AND pal.createdAt >= :startDate AND pal.createdAt <= :endDate")
    BigDecimal getTotalAmountByDateRange(@Param("startDate") Instant startDate, @Param("endDate") Instant endDate);
}

