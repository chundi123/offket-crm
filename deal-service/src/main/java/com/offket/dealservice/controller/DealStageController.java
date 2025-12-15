package com.offket.dealservice.controller;

import com.offket.dealservice.dto.DealStageRequest;
import com.offket.dealservice.dto.DealStageResponse;
import com.offket.dealservice.service.DealStageService;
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
@RequestMapping("/api/deal-stages")
@RequiredArgsConstructor
public class DealStageController {

    private final DealStageService dealStageService;

    @PostMapping
    public ResponseEntity<DealStageResponse> create(@Valid @RequestBody DealStageRequest request) {
        return ResponseEntity.status(201).body(dealStageService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DealStageResponse> update(@PathVariable Long id, @Valid @RequestBody DealStageRequest request) {
        return ResponseEntity.ok(dealStageService.update(id, request));
    }

    @GetMapping
    public ResponseEntity<List<DealStageResponse>> list() {
        return ResponseEntity.ok(dealStageService.list());
    }
}

