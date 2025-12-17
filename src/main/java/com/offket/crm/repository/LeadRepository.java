package com.offket.crm.repository;

import com.offket.crm.model.Lead;
import com.offket.crm.model.LeadStatus;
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
public interface LeadRepository extends JpaRepository<Lead, Long> {
    List<Lead> findByAssignedToId(Long assignedToId);
    List<Lead> findByStatus(LeadStatus status);
    Page<Lead> findByStatus(LeadStatus status, Pageable pageable);
    long countByStatus(LeadStatus status);
    
    @Query("SELECT l FROM Lead l WHERE l.createdAt BETWEEN :startDate AND :endDate")
    List<Lead> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT l FROM Lead l WHERE l.assignedTo.id = :userId AND l.status = :status")
    List<Lead> findByAssignedToIdAndStatus(@Param("userId") Long userId, @Param("status") LeadStatus status);
    
    @Query("SELECT l FROM Lead l WHERE l.leadCreator.id = :userId")
    Page<Lead> findByLeadCreatorId(@Param("userId") Long userId, Pageable pageable);
    
    @EntityGraph(attributePaths = {"assignedTo", "leadCreator", "contact", "aiLeadScore"})
    @Query("SELECT l FROM Lead l WHERE l.leadCreator.id = :userId OR l.assignedTo.id = :userId")
    Page<Lead> findByLeadCreatorIdOrAssignedToId(@Param("userId") Long userId, Pageable pageable);
    
    @EntityGraph(attributePaths = {"assignedTo", "leadCreator", "contact", "aiLeadScore"})
    @Override
    Page<Lead> findAll(Pageable pageable);
    
    @Query("SELECT l FROM Lead l WHERE l.leadCreator.id = :creatorId OR l.assignedTo.id = :assigneeId")
    List<Lead> findByLeadCreatorIdOrAssignedToId(@Param("creatorId") Long creatorId, @Param("assigneeId") Long assigneeId);
    
    // Admin context filtering methods
    @Query("SELECT l FROM Lead l WHERE l.leadCreator.id IN :userIds OR l.assignedTo.id IN :userIds")
    Page<Lead> findByAdminContextUserIds(@Param("userIds") java.util.List<Long> userIds, Pageable pageable);
    
    @Query("SELECT l FROM Lead l WHERE (l.leadCreator.id IN :userIds OR l.assignedTo.id IN :userIds)")
    List<Lead> findAllByAdminContextUserIds(@Param("userIds") java.util.List<Long> userIds);
    
    @Query("SELECT COUNT(l) FROM Lead l WHERE l.leadCreator.id IN :userIds OR l.assignedTo.id IN :userIds")
    long countByAdminContextUserIds(@Param("userIds") java.util.List<Long> userIds);
    
    @Query("SELECT l FROM Lead l WHERE (l.leadCreator.id IN :userIds OR l.assignedTo.id IN :userIds) AND l.status = :status")
    Page<Lead> findByAdminContextUserIdsAndStatus(@Param("userIds") java.util.List<Long> userIds, @Param("status") LeadStatus status, Pageable pageable);
    
    List<Lead> findByUpdatedAtAfter(LocalDateTime dateTime);
    
    // New methods for automation
    List<Lead> findByAssignedToIsNull();
    
    @Query("SELECT l.assignedTo.id, COUNT(l) FROM Lead l WHERE l.assignedTo IS NOT NULL GROUP BY l.assignedTo.id")
    List<Object[]> countLeadsByAssignedTo();
    
    List<Lead> findByStatusInAndUpdatedAtBefore(List<LeadStatus> statuses, LocalDateTime dateTime);
}