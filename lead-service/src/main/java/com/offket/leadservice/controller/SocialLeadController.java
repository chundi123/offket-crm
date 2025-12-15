package com.offket.leadservice.controller;

import com.offket.leadservice.dto.LeadResponse;
import com.offket.leadservice.dto.SocialLeadRequest;
import com.offket.leadservice.service.SocialLeadSyncService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/social/leads")
@RequiredArgsConstructor
public class SocialLeadController {

    private final SocialLeadSyncService socialLeadSyncService;

    @PostMapping("/{platform}")
    public ResponseEntity<LeadResponse> ingest(
            @PathVariable String platform,
            @RequestHeader(name = HttpHeaders.AUTHORIZATION) String token,
            @Valid @RequestBody SocialLeadRequest request) {
        request.setPlatform(platform);
        String bearer = token != null && token.startsWith("Bearer ") ? token.substring(7) : token;
        return ResponseEntity.status(201).body(socialLeadSyncService.ingest(bearer, request));
    }
}

