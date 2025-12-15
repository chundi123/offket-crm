package com.offket.crm.controller;

import com.offket.crm.dto.PageResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/whatsapp")
@PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPER_ADMIN')")
public class WhatsAppController {

    @GetMapping("/conversations")
    public ResponseEntity<PageResponse<Map<String, Object>>> getConversations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        
        // Return empty conversations for now - can be implemented later
        List<Map<String, Object>> conversations = new ArrayList<>();
        
        PageResponse<Map<String, Object>> response = new PageResponse<>(
            conversations,
            page,
            size,
            0,
            0
        );
        
        return ResponseEntity.ok(response);
    }
}

