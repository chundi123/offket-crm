package com.offket.ticketservice.service.impl;

import com.offket.ticketservice.dto.*;
import com.offket.ticketservice.exception.ResourceNotFoundException;
import com.offket.ticketservice.model.*;
import com.offket.ticketservice.repository.TicketCommentRepository;
import com.offket.ticketservice.repository.TicketRepository;
import com.offket.ticketservice.repository.TicketUpdateRepository;
import com.offket.ticketservice.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketServiceImpl implements TicketService {

    private final TicketRepository ticketRepository;
    private final TicketCommentRepository commentRepository;
    private final TicketUpdateRepository updateRepository;
    private final TicketMapper ticketMapper;
    private final TicketNumberGenerator ticketNumberGenerator;
    private final NotificationService notificationService;
    private final SLAService slaService;

    @Override
    @Transactional
    public TicketResponse create(TicketRequest request) {
        String ticketNumber = ticketNumberGenerator.generateTicketNumber();
        
        // Calculate SLA deadline if provided
        Instant slaDeadline = null;
        if (request.getSlaHours() != null && request.getSlaHours() > 0) {
            slaDeadline = Instant.now().plus(request.getSlaHours(), ChronoUnit.HOURS);
        }

        Ticket ticket = ticketMapper.toEntity(request, ticketNumber, slaDeadline);
        Ticket saved = ticketRepository.save(ticket);

        // Track creation as update
        trackUpdate(saved, "status", null, saved.getStatus().toString());

        // Send notification
        notificationService.notifyTicketCreated(saved);

        // Update SLA state
        slaService.updateTicketSLAState(saved);

        return enrichResponse(ticketMapper.toResponse(saved));
    }

    @Override
    @Transactional
    public TicketResponse update(Long id, TicketUpdateRequest request) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + id));

        TicketStatus oldStatus = ticket.getStatus();
        TicketPriority oldPriority = ticket.getPriority();
        Long oldAssignedTo = ticket.getAssignedToUserId();

        // Calculate SLA deadline if provided
        Instant slaDeadline = ticket.getSlaDeadline();
        if (request.getSlaHours() != null && request.getSlaHours() > 0) {
            slaDeadline = Instant.now().plus(request.getSlaHours(), ChronoUnit.HOURS);
        }

        ticketMapper.updateEntity(ticket, request, slaDeadline);

        // Track changes
        if (request.getStatus() != null && request.getStatus() != oldStatus) {
            trackUpdate(ticket, "status", oldStatus.toString(), request.getStatus().toString());
        }
        if (request.getPriority() != null && request.getPriority() != oldPriority) {
            trackUpdate(ticket, "priority", oldPriority.toString(), request.getPriority().toString());
        }
        if (request.getAssignedToUserId() != null && !request.getAssignedToUserId().equals(oldAssignedTo)) {
            trackUpdate(ticket, "assignedTo", String.valueOf(oldAssignedTo), String.valueOf(request.getAssignedToUserId()));
        }

        Ticket saved = ticketRepository.save(ticket);

        // Update SLA state
        slaService.updateTicketSLAState(saved);

        // Send notification
        notificationService.notifyTicketUpdated(saved, "Ticket has been updated");

        return enrichResponse(ticketMapper.toResponse(saved));
    }

    @Override
    public TicketResponse getById(Long id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + id));
        return enrichResponse(ticketMapper.toResponse(ticket));
    }

    @Override
    public TicketResponse getByTicketNumber(String ticketNumber) {
        Ticket ticket = ticketRepository.findByTicketNumber(ticketNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with number: " + ticketNumber));
        return enrichResponse(ticketMapper.toResponse(ticket));
    }

    @Override
    public Page<TicketResponse> list(TicketStatus status, TicketPriority priority,
                                     Long assignedToUserId, Long organizationId,
                                     Long teamId, SLAState slaState, String searchTerm,
                                     Pageable pageable) {
        Page<Ticket> tickets = ticketRepository.searchTickets(
                status, priority, assignedToUserId, organizationId, teamId, slaState, searchTerm, pageable);
        return tickets.map(ticket -> enrichResponse(ticketMapper.toResponse(ticket)));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + id));
        ticketRepository.delete(ticket);
    }

    @Override
    @Transactional
    public TicketResponse resolve(Long id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + id));

        ticket.setStatus(TicketStatus.RESOLVED);
        ticket.setResolvedAt(Instant.now());
        ticket.setSlaState(SLAState.RESOLVED);

        Ticket saved = ticketRepository.save(ticket);
        trackUpdate(saved, "status", ticket.getStatus().toString(), TicketStatus.RESOLVED.toString());

        notificationService.notifyTicketResolved(saved);
        return enrichResponse(ticketMapper.toResponse(saved));
    }

    @Override
    @Transactional
    public TicketResponse close(Long id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + id));

        ticket.setStatus(TicketStatus.CLOSED);
        ticket.setClosedAt(Instant.now());
        ticket.setSlaState(SLAState.RESOLVED);

        Ticket saved = ticketRepository.save(ticket);
        trackUpdate(saved, "status", ticket.getStatus().toString(), TicketStatus.CLOSED.toString());

        notificationService.notifyTicketClosed(saved);
        return enrichResponse(ticketMapper.toResponse(saved));
    }

    @Override
    @Transactional
    public TicketResponse reopen(Long id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + id));

        ticket.setStatus(TicketStatus.REOPENED);
        ticket.setResolvedAt(null);
        ticket.setClosedAt(null);

        Ticket saved = ticketRepository.save(ticket);
        trackUpdate(saved, "status", ticket.getStatus().toString(), TicketStatus.REOPENED.toString());

        slaService.updateTicketSLAState(saved);
        notificationService.notifyTicketUpdated(saved, "Ticket has been reopened");

        return enrichResponse(ticketMapper.toResponse(saved));
    }

    @Override
    @Transactional
    public TicketCommentResponse addComment(TicketCommentRequest request) {
        Ticket ticket = ticketRepository.findById(request.getTicketId())
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + request.getTicketId()));

        TicketComment comment = TicketComment.builder()
                .ticket(ticket)
                .comment(request.getComment())
                .isInternal(request.getIsInternal() != null ? request.getIsInternal() : false)
                .commentTimestamp(Instant.now())
                .build();

        TicketComment saved = commentRepository.save(comment);

        // Update first response time if this is the first comment
        if (ticket.getFirstResponseAt() == null) {
            ticket.setFirstResponseAt(Instant.now());
            ticketRepository.save(ticket);
        }

        notificationService.notifyTicketUpdated(ticket, "New comment added");

        return TicketCommentResponse.builder()
                .id(saved.getId())
                .ticketId(saved.getTicket().getId())
                .ticketNumber(saved.getTicket().getTicketNumber())
                .comment(saved.getComment())
                .commentBy(saved.getCommentBy())
                .isInternal(saved.getIsInternal())
                .commentTimestamp(saved.getCommentTimestamp())
                .createdAt(saved.getCreatedAt())
                .updatedAt(saved.getUpdatedAt())
                .build();
    }

    @Override
    public List<TicketCommentResponse> getComments(Long ticketId) {
        List<TicketComment> comments = commentRepository.findByTicketIdOrderByCommentTimestampDesc(ticketId);
        return comments.stream()
                .map(c -> TicketCommentResponse.builder()
                        .id(c.getId())
                        .ticketId(c.getTicket().getId())
                        .ticketNumber(c.getTicket().getTicketNumber())
                        .comment(c.getComment())
                        .commentBy(c.getCommentBy())
                        .isInternal(c.getIsInternal())
                        .commentTimestamp(c.getCommentTimestamp())
                        .createdAt(c.getCreatedAt())
                        .updatedAt(c.getUpdatedAt())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public Long getTicketCount(TicketStatus status) {
        return ticketRepository.countByStatus(status);
    }

    @Override
    public Long getTicketCountBySlaState(SLAState slaState) {
        return ticketRepository.countBySlaState(slaState);
    }

    private void trackUpdate(Ticket ticket, String field, String oldValue, String newValue) {
        TicketUpdate update = TicketUpdate.builder()
                .ticket(ticket)
                .field(field)
                .oldValue(oldValue)
                .newValue(newValue)
                .updateTimestamp(Instant.now())
                .build();
        updateRepository.save(update);
    }

    private TicketResponse enrichResponse(TicketResponse response) {
        Long commentCount = commentRepository.countByTicketId(response.getId());
        Long updateCount = updateRepository.countByTicketId(response.getId());
        
        response.setCommentCount(commentCount);
        response.setUpdateCount(updateCount);
        return response;
    }
}

