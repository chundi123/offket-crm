package com.offket.crm.controller;

import com.offket.crm.model.SupportTicket;
import com.offket.crm.service.SupportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/support")
public class SupportController {

    @Autowired
    private SupportService supportService;

    @PreAuthorize("hasAnyAuthority('ROLE_SUPPORT', 'ROLE_ADMIN', 'ROLE_SUPER_ADMIN')")
    @PostMapping("/create")
    public ResponseEntity<SupportTicket> createTicket(@RequestBody SupportTicket ticket) {
        return ResponseEntity.ok(supportService.createTicket(ticket));
    }

    @PreAuthorize("hasAnyAuthority('ROLE_SUPPORT', 'ROLE_ADMIN', 'ROLE_SUPER_ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<List<SupportTicket>> getAllTickets() {
        return ResponseEntity.ok(supportService.getAllTickets());
    }

    @PreAuthorize("hasAnyAuthority('ROLE_SUPPORT', 'ROLE_ADMIN', 'ROLE_SUPER_ADMIN')")
    @GetMapping("/status")
    public ResponseEntity<List<SupportTicket>> getTicketsByStatus(@RequestParam String status) {
        return ResponseEntity.ok(supportService.getTicketsByStatus(status));
    }
    @PreAuthorize("hasAnyAuthority('ROLE_SUPPORT', 'ROLE_ADMIN', 'ROLE_SUPER_ADMIN')")
    @GetMapping("/recent")
    public ResponseEntity<List<SupportTicket>> getRecentTickets() {
        return ResponseEntity.ok(supportService.getRecentTickets());
    }
}