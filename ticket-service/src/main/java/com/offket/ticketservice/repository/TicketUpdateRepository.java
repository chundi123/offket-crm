package com.offket.ticketservice.repository;

import com.offket.ticketservice.model.TicketUpdate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketUpdateRepository extends JpaRepository<TicketUpdate, Long> {

    List<TicketUpdate> findByTicketIdOrderByUpdateTimestampDesc(Long ticketId);

    @Query("SELECT COUNT(u) FROM TicketUpdate u WHERE u.ticket.id = :ticketId")
    Long countByTicketId(@Param("ticketId") Long ticketId);
}

