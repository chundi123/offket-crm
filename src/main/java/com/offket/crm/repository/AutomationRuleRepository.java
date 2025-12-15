package com.offket.crm.repository;

import com.offket.crm.model.AutomationRule;
import com.offket.crm.model.EntityType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AutomationRuleRepository extends JpaRepository<AutomationRule, Long> {

    List<AutomationRule> findByEntityTypeAndIsActiveTrue(EntityType entityType);

    List<AutomationRule> findByTriggerTypeAndIsActiveTrue(AutomationRule.AutomationTriggerType triggerType);

    List<AutomationRule> findByIsActiveTrue();

    Page<AutomationRule> findByIsActiveTrue(Pageable pageable);

    @Query("SELECT ar FROM AutomationRule ar WHERE ar.isActive = true " +
           "AND ar.entityType = :entityType " +
           "AND ar.triggerType = :triggerType " +
           "ORDER BY ar.priority DESC")
    List<AutomationRule> findActiveRulesByEntityAndTrigger(
            @Param("entityType") EntityType entityType,
            @Param("triggerType") AutomationRule.AutomationTriggerType triggerType
    );

    @Query("SELECT ar FROM AutomationRule ar WHERE ar.isActive = true " +
           "AND ar.triggerType = 'SCHEDULED' " +
           "AND (ar.nextExecutionAt IS NULL OR ar.nextExecutionAt <= :now) " +
           "ORDER BY ar.priority DESC")
    List<AutomationRule> findScheduledRulesToExecute(@Param("now") LocalDateTime now);

    @Query("SELECT ar FROM AutomationRule ar WHERE ar.isActive = true " +
           "AND ar.entityType = :entityType " +
           "ORDER BY ar.priority DESC")
    List<AutomationRule> findActiveRulesByEntityType(@Param("entityType") EntityType entityType);
}

