package com.offket.crm.controller;

import com.offket.crm.model.Setting;
import com.offket.crm.service.SettingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/settings")
@PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPER_ADMIN')")
public class SettingController {

    @Autowired
    private SettingService settingService;

    @Operation(summary = "Create a new setting")
    @PostMapping
    public ResponseEntity<Setting> createSetting(@Valid @RequestBody Setting setting) {
        return ResponseEntity.ok(settingService.createSetting(setting));
    }

    @Operation(summary = "Get setting by ID")
    @GetMapping("/{id}")
    public ResponseEntity<Setting> getSettingById(
            @Parameter(description = "Setting ID") @PathVariable Long id) {
        return ResponseEntity.ok(settingService.getSettingById(id));
    }

    @Operation(summary = "Get all settings with pagination")
    @GetMapping
    public ResponseEntity<Page<Setting>> getAllSettings(Pageable pageable) {
        return ResponseEntity.ok(settingService.getAllSettings(pageable));
    }

    @Operation(summary = "Update setting by ID")
    @PutMapping("/{id}")
    public ResponseEntity<Setting> updateSetting(
            @Parameter(description = "Setting ID") @PathVariable Long id,
            @Valid @RequestBody Setting setting) {
        return ResponseEntity.ok(settingService.updateSetting(id, setting));
    }

    @Operation(summary = "Delete setting by ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSetting(
            @Parameter(description = "Setting ID") @PathVariable Long id) {
        settingService.deleteSetting(id);
        return ResponseEntity.noContent().build();
    }
}