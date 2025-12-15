package com.offket.leadservice.controller;

import com.offket.leadservice.dto.LeadStatusRequest;
import com.offket.leadservice.model.LeadStatus;
import com.offket.leadservice.service.LeadStatusService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/lead-status")
@RequiredArgsConstructor
public class LeadStatusController {

    private final LeadStatusService leadStatusService;

    @PostMapping
    public ResponseEntity<LeadStatus> create(@Valid @RequestBody LeadStatusRequest request) {
        return ResponseEntity.status(201).body(leadStatusService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LeadStatus> update(@PathVariable Long id, @Valid @RequestBody LeadStatusRequest request) {
        return ResponseEntity.ok(leadStatusService.update(id, request));
    }

    @GetMapping
    public ResponseEntity<List<LeadStatus>> list() {
        return ResponseEntity.ok(leadStatusService.list());
    }
}

