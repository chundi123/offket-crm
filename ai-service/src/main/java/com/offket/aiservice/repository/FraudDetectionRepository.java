package com.offket.aiservice.repository;

import com.offket.aiservice.model.FraudDetection;
import com.offket.aiservice.model.FraudRiskLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FraudDetectionRepository extends JpaRepository<FraudDetection, Long> {

    Optional<FraudDetection> findByEntityTypeAndEntityId(String entityType, Long entityId);

    Page<FraudDetection> findByRiskLevel(FraudRiskLevel riskLevel, Pageable pageable);

    @Query("SELECT fd FROM FraudDetection fd WHERE fd.riskScore >= :minScore")
    List<FraudDetection> findByHighRisk(@Param("minScore") Double minScore);

    @Query("SELECT fd FROM FraudDetection fd WHERE fd.isFlagged = true")
    List<FraudDetection> findFlaggedFrauds();

    Page<FraudDetection> findByEntityType(String entityType, Pageable pageable);
}

