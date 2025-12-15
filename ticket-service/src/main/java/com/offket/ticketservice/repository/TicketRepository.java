package com.offket.ticketservice.repository;

import com.offket.ticketservice.model.SLAState;
import com.offket.ticketservice.model.Ticket;
import com.offket.ticketservice.model.TicketPriority;
import com.offket.ticketservice.model.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    Optional<Ticket> findByTicketNumber(String ticketNumber);

    Page<Ticket> findByStatus(TicketStatus status, Pageable pageable);

    Page<Ticket> findByPriority(TicketPriority priority, Pageable pageable);

    Page<Ticket> findByAssignedToUserId(Long assignedToUserId, Pageable pageable);

    Page<Ticket> findByCustomerId(Long customerId, Pageable pageable);

    Page<Ticket> findByOrganizationId(Long organizationId, Pageable pageable);

    Page<Ticket> findByTeamId(Long teamId, Pageable pageable);

    List<Ticket> findBySlaState(SLAState slaState);

    List<Ticket> findByEscalated(Boolean escalated);

    @Query("SELECT t FROM Ticket t WHERE " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:priority IS NULL OR t.priority = :priority) AND " +
           "(:assignedToUserId IS NULL OR t.assignedToUserId = :assignedToUserId) AND " +
           "(:organizationId IS NULL OR t.organizationId = :organizationId) AND " +
           "(:teamId IS NULL OR t.teamId = :teamId) AND " +
           "(:slaState IS NULL OR t.slaState = :slaState) AND " +
           "(:searchTerm IS NULL OR " +
           "LOWER(t.subject) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(t.ticketNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Ticket> searchTickets(
            @Param("status") TicketStatus status,
            @Param("priority") TicketPriority priority,
            @Param("assignedToUserId") Long assignedToUserId,
            @Param("organizationId") Long organizationId,
            @Param("teamId") Long teamId,
            @Param("slaState") SLAState slaState,
            @Param("searchTerm") String searchTerm,
            Pageable pageable
    );

    @Query("SELECT t FROM Ticket t WHERE t.slaDeadline IS NOT NULL AND t.slaDeadline <= :deadline AND t.status NOT IN ('CLOSED', 'RESOLVED')")
    List<Ticket> findTicketsWithApproachingSla(@Param("deadline") Instant deadline);

    @Query("SELECT t FROM Ticket t WHERE t.dueDate IS NOT NULL AND t.dueDate < :now AND t.status NOT IN ('CLOSED', 'RESOLVED')")
    List<Ticket> findOverdueTickets(@Param("now") Instant now);

    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.status = :status")
    Long countByStatus(@Param("status") TicketStatus status);

    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.slaState = :slaState")
    Long countBySlaState(@Param("slaState") SLAState slaState);
}

