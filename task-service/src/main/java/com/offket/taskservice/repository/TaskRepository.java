package com.offket.taskservice.repository;

import com.offket.taskservice.model.EntityType;
import com.offket.taskservice.model.Task;
import com.offket.taskservice.model.TaskPriority;
import com.offket.taskservice.model.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    Page<Task> findByAssignedToUserId(Long assignedToUserId, Pageable pageable);

    Page<Task> findByStatus(TaskStatus status, Pageable pageable);

    Page<Task> findByPriority(TaskPriority priority, Pageable pageable);

    Page<Task> findByOrganizationId(Long organizationId, Pageable pageable);

    Page<Task> findByTeamId(Long teamId, Pageable pageable);

    List<Task> findByRelatedEntityTypeAndRelatedEntityId(EntityType entityType, Long entityId);

    @Query("SELECT t FROM Task t WHERE t.dueDate IS NOT NULL AND t.dueDate < :now AND t.status NOT IN ('COMPLETED', 'CANCELLED')")
    List<Task> findOverdueTasks(@Param("now") Instant now);

    @Query("SELECT t FROM Task t WHERE t.dueDate IS NOT NULL AND t.dueDate BETWEEN :start AND :end AND t.status NOT IN ('COMPLETED', 'CANCELLED')")
    List<Task> findTasksDueBetween(@Param("start") Instant start, @Param("end") Instant end);

    @Query("SELECT t FROM Task t WHERE " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:priority IS NULL OR t.priority = :priority) AND " +
           "(:assignedToUserId IS NULL OR t.assignedToUserId = :assignedToUserId) AND " +
           "(:organizationId IS NULL OR t.organizationId = :organizationId) AND " +
           "(:teamId IS NULL OR t.teamId = :teamId) AND " +
           "(:searchTerm IS NULL OR " +
           "LOWER(t.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Task> searchTasks(
            @Param("status") TaskStatus status,
            @Param("priority") TaskPriority priority,
            @Param("assignedToUserId") Long assignedToUserId,
            @Param("organizationId") Long organizationId,
            @Param("teamId") Long teamId,
            @Param("searchTerm") String searchTerm,
            Pageable pageable
    );

    @Query("SELECT COUNT(t) FROM Task t WHERE t.status = :status")
    Long countByStatus(@Param("status") TaskStatus status);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.assignedToUserId = :userId AND t.status NOT IN ('COMPLETED', 'CANCELLED')")
    Long countActiveTasksByUser(@Param("userId") Long userId);
}

