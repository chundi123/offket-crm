package com.offket.taskservice.repository;

import com.offket.taskservice.model.CalendarProvider;
import com.offket.taskservice.model.CalendarSync;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CalendarSyncRepository extends JpaRepository<CalendarSync, Long> {

    List<CalendarSync> findByTaskId(Long taskId);

    Optional<CalendarSync> findByTaskIdAndProvider(Long taskId, CalendarProvider provider);

    List<CalendarSync> findByUserIdAndProvider(Long userId, CalendarProvider provider);

    Optional<CalendarSync> findByCalendarEventIdAndProvider(String calendarEventId, CalendarProvider provider);
}

