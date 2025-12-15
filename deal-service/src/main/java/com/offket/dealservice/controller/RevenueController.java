package com.offket.dealservice.controller;

import com.offket.dealservice.dto.RevenueRequest;
import com.offket.dealservice.dto.RevenueResponse;
import com.offket.dealservice.service.RevenueService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/deals/{dealId}/revenue")
@RequiredArgsConstructor
public class RevenueController {

    private final RevenueService revenueService;

    @PostMapping
    public ResponseEntity<RevenueResponse> add(@PathVariable Long dealId, @Valid @RequestBody RevenueRequest request) {
        return ResponseEntity.status(201).body(revenueService.add(dealId, request));
    }

    @GetMapping
    public ResponseEntity<List<RevenueResponse>> list(@PathVariable Long dealId) {
        return ResponseEntity.ok(revenueService.listByDeal(dealId));
    }

    @DeleteMapping("/{revenueId}")
    public ResponseEntity<Void> delete(@PathVariable Long revenueId) {
        revenueService.delete(revenueId);
        return ResponseEntity.noContent().build();
    }
}

