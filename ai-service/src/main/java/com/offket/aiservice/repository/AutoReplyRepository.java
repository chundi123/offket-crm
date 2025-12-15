package com.offket.aiservice.repository;

import com.offket.aiservice.model.AutoReply;
import com.offket.aiservice.model.AutoReplyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AutoReplyRepository extends JpaRepository<AutoReply, Long> {

    List<AutoReply> findByTicketIdOrderByCreatedAtDesc(Long ticketId);

    Page<AutoReply> findByStatus(AutoReplyStatus status, Pageable pageable);

    Optional<AutoReply> findByTicketIdAndStatus(Long ticketId, AutoReplyStatus status);
}

