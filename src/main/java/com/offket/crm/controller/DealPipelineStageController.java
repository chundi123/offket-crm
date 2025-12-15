package com.offket.crm.controller;

import com.offket.crm.dto.deal.DealPipelineStageDto;
import com.offket.crm.model.DealPipelineStage;
import com.offket.crm.service.DealPipelineStageService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/deal-pipeline-stages")
@PreAuthorize("hasAnyRole('ADMIN', 'SALES', 'SALE')")
public class DealPipelineStageController {

    @Autowired
    private DealPipelineStageService dealPipelineStageService;
    
    private DealPipelineStageDto convertToDto(DealPipelineStage stage) {
        DealPipelineStageDto dto = new DealPipelineStageDto();
        dto.setId(stage.getId());
        dto.setName(stage.getName());
        dto.setDescription(stage.getDescription());
        dto.setOrderIndex(stage.getOrderIndex());
        dto.setWinProbability(stage.getWinProbability());
        dto.setIsActive(stage.getIsActive());
        return dto;
    }
    
    private DealPipelineStage convertToEntity(DealPipelineStageDto dto) {
        DealPipelineStage stage = new DealPipelineStage();
        stage.setId(dto.getId());
        stage.setName(dto.getName());
        stage.setDescription(dto.getDescription());
        stage.setOrderIndex(dto.getOrderIndex());
        stage.setWinProbability(dto.getWinProbability());
        stage.setIsActive(dto.getIsActive());
        return stage;
    }

    // GET ALL PIPELINE STAGES
    @GetMapping
    public ResponseEntity<List<DealPipelineStageDto>> getAllPipelineStages() {
        List<DealPipelineStageDto> stages = dealPipelineStageService.getAllPipelineStages().stream()
                .map(this::convertToDto)
                .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(stages);
    }

    // GET ACTIVE PIPELINE STAGES
    @GetMapping("/active")
    public ResponseEntity<List<DealPipelineStageDto>> getActivePipelineStages() {
        List<DealPipelineStageDto> stages = dealPipelineStageService.getActivePipelineStages().stream()
                .map(this::convertToDto)
                .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(stages);
    }

    // GET PIPELINE STAGE BY ID
    @GetMapping("/{id}")
    public ResponseEntity<DealPipelineStageDto> getPipelineStageById(@PathVariable Long id) {
        DealPipelineStageDto stage = convertToDto(dealPipelineStageService.getPipelineStageById(id));
        return ResponseEntity.ok(stage);
    }

    // CREATE PIPELINE STAGE
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPER_ADMIN')")
    public ResponseEntity<DealPipelineStageDto> createPipelineStage(@Valid @RequestBody DealPipelineStageDto pipelineStageDto) {
        DealPipelineStage stage = convertToEntity(pipelineStageDto);
        DealPipelineStage createdStage = dealPipelineStageService.createPipelineStage(stage);
        return ResponseEntity.status(201).body(convertToDto(createdStage));
    }

    // UPDATE PIPELINE STAGE
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPER_ADMIN')")
    public ResponseEntity<DealPipelineStageDto> updatePipelineStage(
            @PathVariable Long id,
            @Valid @RequestBody DealPipelineStageDto pipelineStageDto) {
        DealPipelineStage stage = convertToEntity(pipelineStageDto);
        DealPipelineStage updatedStage = dealPipelineStageService.updatePipelineStage(id, stage);
        return ResponseEntity.ok(convertToDto(updatedStage));
    }

    // DELETE PIPELINE STAGE
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPER_ADMIN')")
    public ResponseEntity<Void> deletePipelineStage(@PathVariable Long id) {
        dealPipelineStageService.deletePipelineStage(id);
        return ResponseEntity.noContent().build();
    }
}