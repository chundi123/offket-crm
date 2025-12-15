package com.offket.ticketservice.service;

import com.offket.ticketservice.dto.TicketRequest;
import com.offket.ticketservice.dto.TicketResponse;
import com.offket.ticketservice.dto.TicketUpdateRequest;
import com.offket.ticketservice.model.Ticket;
import com.offket.ticketservice.model.TicketPriority;
import com.offket.ticketservice.model.TicketStatus;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
public class TicketMapper {

    public Ticket toEntity(TicketRequest request, String ticketNumber, Instant slaDeadline) {
        return Ticket.builder()
                .ticketNumber(ticketNumber)
                .subject(request.getSubject())
                .description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : TicketStatus.OPEN)
                .priority(request.getPriority() != null ? request.getPriority() : TicketPriority.MEDIUM)
                .customerId(request.getCustomerId())
                .contactId(request.getContactId())
                .assignedToUserId(request.getAssignedToUserId())
                .queueId(request.getQueueId())
                .dueDate(request.getDueDate())
                .slaDeadline(slaDeadline)
                .dealId(request.getDealId())
                .organizationId(request.getOrganizationId())
                .teamId(request.getTeamId())
                .build();
    }

    public TicketResponse toResponse(Ticket ticket) {
        Long remainingSlaMinutes = null;
        if (ticket.getSlaDeadline() != null && ticket.getCreatedAt() != null) {
            Instant now = Instant.now();
            if (now.isBefore(ticket.getSlaDeadline())) {
                remainingSlaMinutes = ChronoUnit.MINUTES.between(now, ticket.getSlaDeadline());
            }
        }

        return TicketResponse.builder()
                .id(ticket.getId())
                .ticketNumber(ticket.getTicketNumber())
                .subject(ticket.getSubject())
                .description(ticket.getDescription())
                .status(ticket.getStatus())
                .priority(ticket.getPriority())
                .customerId(ticket.getCustomerId())
                .contactId(ticket.getContactId())
                .assignedToUserId(ticket.getAssignedToUserId())
                .queueId(ticket.getQueueId())
                .dueDate(ticket.getDueDate())
                .slaDeadline(ticket.getSlaDeadline())
                .slaState(ticket.getSlaState())
                .firstResponseAt(ticket.getFirstResponseAt())
                .resolvedAt(ticket.getResolvedAt())
                .closedAt(ticket.getClosedAt())
                .dealId(ticket.getDealId())
                .organizationId(ticket.getOrganizationId())
                .teamId(ticket.getTeamId())
                .createdBy(ticket.getCreatedBy())
                .escalated(ticket.getEscalated())
                .escalationCount(ticket.getEscalationCount())
                .escalatedToUserId(ticket.getEscalatedToUserId())
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .remainingSlaMinutes(remainingSlaMinutes)
                .build();
    }

    public void updateEntity(Ticket ticket, TicketUpdateRequest request, Instant slaDeadline) {
        if (request.getSubject() != null) ticket.setSubject(request.getSubject());
        if (request.getDescription() != null) ticket.setDescription(request.getDescription());
        if (request.getStatus() != null) ticket.setStatus(request.getStatus());
        if (request.getPriority() != null) ticket.setPriority(request.getPriority());
        if (request.getAssignedToUserId() != null) ticket.setAssignedToUserId(request.getAssignedToUserId());
        if (request.getQueueId() != null) ticket.setQueueId(request.getQueueId());
        if (request.getDueDate() != null) ticket.setDueDate(request.getDueDate());
        if (slaDeadline != null) ticket.setSlaDeadline(slaDeadline);
    }
}

