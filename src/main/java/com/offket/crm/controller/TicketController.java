package com.offket.crm.controller;

import com.offket.crm.dto.PageResponse;
import com.offket.crm.dto.ticket.TicketRequest;
import com.offket.crm.dto.ticket.TicketResponse;
import com.offket.crm.model.TicketStatus;
import com.offket.crm.model.TicketPriority;
import com.offket.crm.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/tickets")
@PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPPORT', 'ROLE_SUPER_ADMIN')")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    // CREATE
    @PostMapping
    public ResponseEntity<Map<String, Object>> createTicket(@Valid @RequestBody TicketRequest request) {
        TicketResponse response = ticketService.createTicket(request);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("data", response);
        result.put("message", "Ticket added successfully");
        return ResponseEntity.status(201).body(result);
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<TicketResponse> getTicketById(@PathVariable Long id) {
        TicketResponse response = ticketService.getTicket(id);
        return ResponseEntity.ok(response);
    }

    // GET ALL WITH PAGINATION
    @GetMapping
    public ResponseEntity<PageResponse<TicketResponse>> getAllTickets(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) Long assignedTo,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDir) {
        
        // Convert 1-based page to 0-based
        int pageNumber = Math.max(0, page - 1);
        
        Pageable pageable;
        if (sortBy != null && !sortBy.isEmpty()) {
            Sort.Direction sortDirection = (sortDir != null && sortDir.equalsIgnoreCase("asc")) 
                ? Sort.Direction.ASC 
                : Sort.Direction.DESC;
            pageable = PageRequest.of(pageNumber, size, Sort.by(sortDirection, sortBy));
        } else {
            pageable = PageRequest.of(pageNumber, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        }
        
        PageResponse<TicketResponse> response = ticketService.listTickets(pageable);
        return ResponseEntity.ok(response);
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateTicket(
            @PathVariable Long id,
            @Valid @RequestBody TicketRequest request) {
        TicketResponse response = ticketService.updateTicket(id, request);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("data", response);
        result.put("message", "Ticket updated successfully");
        return ResponseEntity.ok(result);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteTicket(@PathVariable Long id) {
        ticketService.deleteTicket(id);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("message", "Ticket deleted successfully");
        return ResponseEntity.ok(result);
    }

    // ASSIGN TICKET TO USER
    @PutMapping("/{ticketId}/assign/{userId}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPER_ADMIN')")
    public ResponseEntity<TicketResponse> assignTicket(
            @PathVariable Long ticketId,
            @PathVariable Long userId) {
        TicketResponse response = ticketService.assignTicketToUser(ticketId, userId);
        return ResponseEntity.ok(response);
    }

    // UPDATE TICKET STATUS
    @PutMapping("/{ticketId}/status/{status}")
    public ResponseEntity<TicketResponse> updateTicketStatus(
            @PathVariable Long ticketId,
            @PathVariable TicketStatus status) {
        TicketResponse response = ticketService.updateTicketStatus(ticketId, status);
        return ResponseEntity.ok(response);
    }

    // UPDATE TICKET PRIORITY
    @PutMapping("/{ticketId}/priority/{priority}")
    public ResponseEntity<TicketResponse> updateTicketPriority(
            @PathVariable Long ticketId,
            @PathVariable TicketPriority priority) {
        TicketResponse response = ticketService.updateTicketPriority(ticketId, priority);
        return ResponseEntity.ok(response);
    }
}