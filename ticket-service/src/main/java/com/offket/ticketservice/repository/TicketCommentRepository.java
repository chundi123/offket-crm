package com.offket.ticketservice.repository;

import com.offket.ticketservice.model.TicketComment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketCommentRepository extends JpaRepository<TicketComment, Long> {

    List<TicketComment> findByTicketIdOrderByCommentTimestampDesc(Long ticketId);

    Page<TicketComment> findByTicketId(Long ticketId, Pageable pageable);

    @Query("SELECT COUNT(c) FROM TicketComment c WHERE c.ticket.id = :ticketId")
    Long countByTicketId(@Param("ticketId") Long ticketId);
}

