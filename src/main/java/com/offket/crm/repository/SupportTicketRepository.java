package com.offket.crm.repository;

import com.offket.crm.model.SupportTicket;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SupportTicketRepository extends JpaRepository<SupportTicket, Long> {
	List<SupportTicket> findByStatus(String status);
}