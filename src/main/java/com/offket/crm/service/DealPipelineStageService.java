package com.offket.crm.service;

import com.offket.crm.model.DealPipelineStage;

import java.util.List;

public interface DealPipelineStageService {
    List<DealPipelineStage> getAllPipelineStages();
    List<DealPipelineStage> getActivePipelineStages();
    DealPipelineStage getPipelineStageById(Long id);
    DealPipelineStage createPipelineStage(DealPipelineStage pipelineStage);
    DealPipelineStage updatePipelineStage(Long id, DealPipelineStage pipelineStage);
    void deletePipelineStage(Long id);
    
    // Additional methods for pipeline stage management
    List<DealPipelineStage> getPipelineStagesOrdered();
    void reorderPipelineStages(List<Long> orderedIds);
}