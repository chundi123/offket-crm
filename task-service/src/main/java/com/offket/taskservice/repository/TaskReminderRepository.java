package com.offket.taskservice.repository;

import com.offket.taskservice.model.ReminderStatus;
import com.offket.taskservice.model.TaskReminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface TaskReminderRepository extends JpaRepository<TaskReminder, Long> {

    List<TaskReminder> findByTaskIdOrderByReminderTimeAsc(Long taskId);

    @Query("SELECT r FROM TaskReminder r WHERE r.reminderTime <= :now AND r.status = 'PENDING'")
    List<TaskReminder> findPendingRemindersDue(@Param("now") Instant now);

    @Query("SELECT COUNT(r) FROM TaskReminder r WHERE r.task.id = :taskId")
    Long countByTaskId(@Param("taskId") Long taskId);
}

