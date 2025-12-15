package com.offket.notificationservice.controller;

import com.offket.notificationservice.dto.NotificationTemplateRequest;
import com.offket.notificationservice.model.NotificationTemplate;
import com.offket.notificationservice.repository.NotificationTemplateRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notification-templates")
@RequiredArgsConstructor
public class NotificationTemplateController {

    private final NotificationTemplateRepository templateRepository;

    @PostMapping
    public ResponseEntity<NotificationTemplate> create(@Valid @RequestBody NotificationTemplateRequest request) {
        NotificationTemplate template = NotificationTemplate.builder()
                .code(request.getCode())
                .type(request.getType())
                .channel(request.getChannel())
                .subject(request.getSubject())
                .body(request.getBody())
                .organizationId(request.getOrganizationId())
                .isActive(true)
                .build();

        NotificationTemplate saved = templateRepository.save(template);
        return ResponseEntity.status(201).body(saved);
    }

    @GetMapping
    public ResponseEntity<List<NotificationTemplate>> list() {
        return ResponseEntity.ok(templateRepository.findAll());
    }

    @GetMapping("/{code}")
    public ResponseEntity<NotificationTemplate> getByCode(@PathVariable String code) {
        return templateRepository.findByCode(code)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/toggle")
    public ResponseEntity<NotificationTemplate> toggle(@PathVariable Long id) {
        NotificationTemplate template = templateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Template not found"));
        template.setIsActive(!template.getIsActive());
        NotificationTemplate saved = templateRepository.save(template);
        return ResponseEntity.ok(saved);
    }
}

