package com.offket.leadservice.controller;

import com.offket.leadservice.dto.LeadRequest;
import com.offket.leadservice.dto.LeadResponse;
import com.offket.leadservice.dto.LeadUpdateRequest;
import com.offket.leadservice.service.LeadService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leads")
@RequiredArgsConstructor
public class LeadController {

    private final LeadService leadService;

    @PostMapping
    public ResponseEntity<LeadResponse> create(@Valid @RequestBody LeadRequest request) {
        return ResponseEntity.status(201).body(leadService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LeadResponse> update(@PathVariable Long id, @Valid @RequestBody LeadUpdateRequest request) {
        return ResponseEntity.ok(leadService.update(id, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LeadResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(leadService.get(id));
    }

    @GetMapping
    public ResponseEntity<List<LeadResponse>> list() {
        return ResponseEntity.ok(leadService.list());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        leadService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

