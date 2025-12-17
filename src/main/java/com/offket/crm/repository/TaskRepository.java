package com.offket.crm.repository;

import com.offket.crm.model.Task;
import com.offket.crm.model.TaskStatus;
import com.offket.crm.model.EntityType;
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
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByAssignedToId(Long assignedToId);
    
    @EntityGraph(attributePaths = {"assignedTo"})
    Page<Task> findByAssignedToId(Long assignedToId, Pageable pageable);
    List<Task> findByStatus(TaskStatus status);
    Page<Task> findByStatus(TaskStatus status, Pageable pageable);
    long countByStatus(TaskStatus status);
    
    // New methods for due dates
    List<Task> findByDueDateBeforeAndStatusNot(LocalDateTime dueDate, TaskStatus status);
    List<Task> findByDueDateBetweenAndStatusNot(LocalDateTime startDate, LocalDateTime endDate, TaskStatus status);
    
    // New methods for entity mapping
    List<Task> findByRelatedEntityTypeAndRelatedEntityId(EntityType entityType, Long entityId);
    
    @Query("SELECT t FROM Task t WHERE t.dueDate BETWEEN :startDate AND :endDate")
    List<Task> findByDueDateBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT t FROM Task t WHERE t.assignedTo.id = :userId AND t.status = :status")
    List<Task> findByAssignedToIdAndStatus(@Param("userId") Long userId, @Param("status") TaskStatus status);
    
    @EntityGraph(attributePaths = {"assignedTo"})
    @Override
    org.springframework.data.domain.Page<Task> findAll(org.springframework.data.domain.Pageable pageable);
    
    @EntityGraph(attributePaths = {"assignedTo"})
    @org.springframework.data.jpa.repository.Query("SELECT t FROM Task t WHERE t.id = :id")
    java.util.Optional<Task> findByIdWithAssignedTo(@org.springframework.data.repository.query.Param("id") Long id);
    
    // Filter by creator (createdBy from BaseEntity)
    @EntityGraph(attributePaths = {"assignedTo"})
    @Query("SELECT t FROM Task t WHERE t.createdBy = :createdBy")
    Page<Task> findByCreatedBy(@Param("createdBy") Long createdBy, Pageable pageable);
}