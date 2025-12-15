package com.offket.ticketservice.service;

import com.offket.ticketservice.dto.*;
import com.offket.ticketservice.model.SLAState;
import com.offket.ticketservice.model.TicketPriority;
import com.offket.ticketservice.model.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TicketService {

    TicketResponse create(TicketRequest request);

    TicketResponse update(Long id, TicketUpdateRequest request);

    TicketResponse getById(Long id);

    TicketResponse getByTicketNumber(String ticketNumber);

    Page<TicketResponse> list(TicketStatus status, TicketPriority priority, 
                             Long assignedToUserId, Long organizationId, 
                             Long teamId, SLAState slaState, String searchTerm, 
                             Pageable pageable);

    void delete(Long id);

    TicketResponse resolve(Long id);

    TicketResponse close(Long id);

    TicketResponse reopen(Long id);

    TicketCommentResponse addComment(TicketCommentRequest request);

    List<TicketCommentResponse> getComments(Long ticketId);

    // Statistics
    Long getTicketCount(TicketStatus status);

    Long getTicketCountBySlaState(SLAState slaState);
}

