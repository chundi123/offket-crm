package com.offket.crm.controller;

import com.offket.crm.dto.WebFormRequest;
import com.offket.crm.service.LeadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webform")
@CrossOrigin(origins = "*")
public class WebFormController {

    @Autowired
    private LeadService leadService;

    @Value("${crm.sales.inbox}")
    private String salesInbox;

    @PostMapping("/lead")
    public ResponseEntity<?> submitLead(@RequestBody WebFormRequest request) {
        try {
            // Create lead from web form data
            leadService.createLeadFromWebForm(request);
            
            return ResponseEntity.ok().body("{\"message\": \"Thank you for your submission. Our team will contact you shortly.\"}");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("{\"error\": \"Failed to process your request. Please try again.\"}");
        }
    }
}