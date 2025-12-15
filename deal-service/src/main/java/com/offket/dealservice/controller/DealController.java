package com.offket.dealservice.controller;

import com.offket.dealservice.dto.DealRequest;
import com.offket.dealservice.dto.DealResponse;
import com.offket.dealservice.dto.DealUpdateRequest;
import com.offket.dealservice.service.DealService;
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
@RequestMapping("/api/deals")
@RequiredArgsConstructor
public class DealController {

    private final DealService dealService;

    @PostMapping
    public ResponseEntity<DealResponse> create(@Valid @RequestBody DealRequest request) {
        return ResponseEntity.status(201).body(dealService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DealResponse> update(@PathVariable Long id, @Valid @RequestBody DealUpdateRequest request) {
        return ResponseEntity.ok(dealService.update(id, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DealResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(dealService.get(id));
    }

    @GetMapping
    public ResponseEntity<List<DealResponse>> list() {
        return ResponseEntity.ok(dealService.list());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        dealService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

