package com.offket.crm.repository;

import com.offket.crm.model.Ticket;
import com.offket.crm.model.TicketPriority;
import com.offket.crm.model.TicketStatus;
import com.offket.crm.model.SLAState;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByAssignedToId(Long assignedToId);
    List<Ticket> findByStatus(TicketStatus status);
    Page<Ticket> findByStatus(TicketStatus status, Pageable pageable);
    long countByStatus(TicketStatus status);
    
    // Added missing methods
    List<Ticket> findByPriority(TicketPriority priority);
    List<Ticket> findByDueDateBeforeAndStatusNot(LocalDateTime dateTime, TicketStatus status);
    List<Ticket> findByAssignedToIsNullAndStatusNot(TicketStatus status);
    List<Ticket> findByStatusAndResolvedAtBefore(TicketStatus status, LocalDateTime dateTime);
    List<Ticket> findByStatusNot(TicketStatus status);
    List<Ticket> findBySlaState(SLAState state);
    
    @Query("SELECT t FROM Ticket t WHERE t.createdAt BETWEEN :startDate AND :endDate")
    List<Ticket> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT t FROM Ticket t WHERE t.assignedTo.id = :userId AND t.status = :status")
    List<Ticket> findByAssignedToIdAndStatus(@Param("userId") Long userId, @Param("status") TicketStatus status);
    
    @Query("SELECT t FROM Ticket t WHERE t.customer.id = :customerId")
    Page<Ticket> findByCustomerId(@Param("customerId") Long customerId, Pageable pageable);
    
    @Query("SELECT t FROM Ticket t WHERE t.deal.id = :dealId")
    List<Ticket> findByDealId(@Param("dealId") Long dealId);
    
    // New methods for automation
    List<Ticket> findByStatusNotIn(List<TicketStatus> statuses);
    List<Ticket> findByStatusInAndUpdatedAtBefore(List<TicketStatus> statuses, LocalDateTime dateTime);
    
    @Query("SELECT t FROM Ticket t WHERE t.assignedTo IS NULL")
    List<Ticket> findByAssignedToIsNull();
    
    @EntityGraph(attributePaths = {"assignedTo", "customer", "contact", "deal"})
    @Override
    Page<Ticket> findAll(Pageable pageable);
}