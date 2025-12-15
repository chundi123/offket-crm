package com.offket.ticketservice.repository;

import com.offket.ticketservice.model.NotificationChannel;
import com.offket.ticketservice.model.TicketNotification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketNotificationRepository extends JpaRepository<TicketNotification, Long> {

    List<TicketNotification> findByTicketIdOrderByCreatedAtDesc(Long ticketId);

    Page<TicketNotification> findByTicketId(Long ticketId, Pageable pageable);

    List<TicketNotification> findByStatus(String status);

    List<TicketNotification> findByChannelAndStatus(NotificationChannel channel, String status);
}

