package com.offket.crm.serviceimpl;

import com.offket.crm.exception.ResourceNotFoundException;
import com.offket.crm.model.DealPipelineStage;
import com.offket.crm.repository.DealPipelineStageRepository;
import com.offket.crm.service.DealPipelineStageService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DealPipelineStageServiceImpl implements DealPipelineStageService {

    private final DealPipelineStageRepository dealPipelineStageRepository;

    public DealPipelineStageServiceImpl(DealPipelineStageRepository dealPipelineStageRepository) {
        this.dealPipelineStageRepository = dealPipelineStageRepository;
    }

    @Override
    public List<DealPipelineStage> getAllPipelineStages() {
        return dealPipelineStageRepository.findAllByOrderByOrderIndexAsc();
    }

    @Override
    public List<DealPipelineStage> getActivePipelineStages() {
        return dealPipelineStageRepository.findByIsActiveTrueOrderByOrderIndexAsc();
    }

    @Override
    public DealPipelineStage getPipelineStageById(Long id) {
        return dealPipelineStageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Deal pipeline stage not found with id: " + id));
    }

    @Override
    public DealPipelineStage createPipelineStage(DealPipelineStage pipelineStage) {
        return dealPipelineStageRepository.save(pipelineStage);
    }

    @Override
    public DealPipelineStage updatePipelineStage(Long id, DealPipelineStage pipelineStage) {
        DealPipelineStage existingStage = dealPipelineStageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Deal pipeline stage not found with id: " + id));

        existingStage.setName(pipelineStage.getName());
        existingStage.setDescription(pipelineStage.getDescription());
        existingStage.setOrderIndex(pipelineStage.getOrderIndex());
        existingStage.setWinProbability(pipelineStage.getWinProbability());
        existingStage.setIsActive(pipelineStage.getIsActive());

        return dealPipelineStageRepository.save(existingStage);
    }

    @Override
    public void deletePipelineStage(Long id) {
        if (!dealPipelineStageRepository.existsById(id)) {
            throw new ResourceNotFoundException("Deal pipeline stage not found with id: " + id);
        }
        dealPipelineStageRepository.deleteById(id);
    }
    
    @Override
    public List<DealPipelineStage> getPipelineStagesOrdered() {
        return dealPipelineStageRepository.findAllByOrderByOrderIndexAsc();
    }
    
    @Override
    public void reorderPipelineStages(List<Long> orderedIds) {
        for (int i = 0; i < orderedIds.size(); i++) {
            Long id = orderedIds.get(i);
            DealPipelineStage stage = dealPipelineStageRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Deal pipeline stage not found with id: " + id));
            stage.setOrderIndex(i);
            dealPipelineStageRepository.save(stage);
        }
    }
}