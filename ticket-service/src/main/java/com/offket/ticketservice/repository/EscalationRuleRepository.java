package com.offket.ticketservice.repository;

import com.offket.ticketservice.model.EscalationRule;
import com.offket.ticketservice.model.TicketPriority;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EscalationRuleRepository extends JpaRepository<EscalationRule, Long> {

    List<EscalationRule> findByPriorityAndIsActiveTrue(TicketPriority priority);

    List<EscalationRule> findByIsActiveTrue();

    Optional<EscalationRule> findByPriorityAndOrganizationIdAndIsActiveTrue(
            TicketPriority priority, Long organizationId);
}

