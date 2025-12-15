package com.offket.leadservice.controller;

import com.offket.leadservice.dto.LeadSourceRequest;
import com.offket.leadservice.model.LeadSource;
import com.offket.leadservice.service.LeadSourceService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/lead-sources")
@RequiredArgsConstructor
public class LeadSourceController {

    private final LeadSourceService leadSourceService;

    @PostMapping
    public ResponseEntity<LeadSource> create(@Valid @RequestBody LeadSourceRequest request) {
        return ResponseEntity.status(201).body(leadSourceService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LeadSource> update(@PathVariable Long id, @Valid @RequestBody LeadSourceRequest request) {
        return ResponseEntity.ok(leadSourceService.update(id, request));
    }

    @GetMapping
    public ResponseEntity<List<LeadSource>> list() {
        return ResponseEntity.ok(leadSourceService.list());
    }
}

