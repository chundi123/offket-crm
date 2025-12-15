package com.offket.ticketservice.controller;

import com.offket.ticketservice.dto.*;
import com.offket.ticketservice.model.SLAState;
import com.offket.ticketservice.model.TicketPriority;
import com.offket.ticketservice.model.TicketStatus;
import com.offket.ticketservice.service.TicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @PostMapping
    public ResponseEntity<TicketResponse> create(@Valid @RequestBody TicketRequest request) {
        return ResponseEntity.status(201).body(ticketService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TicketResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody TicketUpdateRequest request) {
        return ResponseEntity.ok(ticketService.update(id, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.getById(id));
    }

    @GetMapping("/number/{ticketNumber}")
    public ResponseEntity<TicketResponse> getByTicketNumber(@PathVariable String ticketNumber) {
        return ResponseEntity.ok(ticketService.getByTicketNumber(ticketNumber));
    }

    @GetMapping
    public ResponseEntity<Page<TicketResponse>> list(
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) TicketPriority priority,
            @RequestParam(required = false) Long assignedToUserId,
            @RequestParam(required = false) Long organizationId,
            @RequestParam(required = false) Long teamId,
            @RequestParam(required = false) SLAState slaState,
            @RequestParam(required = false) String searchTerm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") Sort.Direction sortDir) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDir, sortBy));
        Page<TicketResponse> tickets = ticketService.list(
                status, priority, assignedToUserId, organizationId, teamId, slaState, searchTerm, pageable);
        return ResponseEntity.ok(tickets);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        ticketService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/resolve")
    public ResponseEntity<TicketResponse> resolve(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.resolve(id));
    }

    @PutMapping("/{id}/close")
    public ResponseEntity<TicketResponse> close(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.close(id));
    }

    @PutMapping("/{id}/reopen")
    public ResponseEntity<TicketResponse> reopen(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.reopen(id));
    }

    @PostMapping("/comments")
    public ResponseEntity<TicketCommentResponse> addComment(@Valid @RequestBody TicketCommentRequest request) {
        return ResponseEntity.status(201).body(ticketService.addComment(request));
    }

    @GetMapping("/{id}/comments")
    public ResponseEntity<List<TicketCommentResponse>> getComments(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.getComments(id));
    }

    @GetMapping("/stats/count")
    public ResponseEntity<Long> getTicketCount(@RequestParam(required = false) TicketStatus status) {
        Long count = status != null 
                ? ticketService.getTicketCount(status)
                : ticketService.getTicketCount(TicketStatus.OPEN);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/stats/sla")
    public ResponseEntity<Long> getTicketCountBySlaState(@RequestParam SLAState slaState) {
        return ResponseEntity.ok(ticketService.getTicketCountBySlaState(slaState));
    }
}

