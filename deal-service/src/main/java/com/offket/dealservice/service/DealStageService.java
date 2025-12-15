package com.offket.dealservice.service;

import com.offket.dealservice.dto.DealStageRequest;
import com.offket.dealservice.dto.DealStageResponse;
import com.offket.dealservice.exception.BadRequestException;
import com.offket.dealservice.exception.ResourceNotFoundException;
import com.offket.dealservice.model.DealStage;
import com.offket.dealservice.repository.DealStageRepository;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DealStageService {

    private final DealStageRepository repository;

    @Transactional
    public DealStageResponse create(DealStageRequest request) {
        repository.findByName(request.getName()).ifPresent(s -> {
            throw new BadRequestException("Stage name already exists");
        });
        DealStage stage = DealStage.builder()
                .name(request.getName())
                .sortOrder(request.getSortOrder())
                .won(request.isWon())
                .lost(request.isLost())
                .defaultProbability(request.getDefaultProbability())
                .build();
        return toResponse(repository.save(stage));
    }

    @Transactional
    public DealStageResponse update(Long id, DealStageRequest request) {
        DealStage stage = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stage not found"));
        stage.setName(request.getName());
        stage.setSortOrder(request.getSortOrder());
        stage.setWon(request.isWon());
        stage.setLost(request.isLost());
        stage.setDefaultProbability(request.getDefaultProbability());
        return toResponse(repository.save(stage));
    }

    public List<DealStageResponse> list() {
        return repository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public DealStage getOrDefault(Long id, String defaultName) {
        if (id != null) {
            return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Stage not found"));
        }
        return repository.findByName(defaultName)
                .orElseThrow(() -> new ResourceNotFoundException("Default stage not configured"));
    }

    private DealStageResponse toResponse(DealStage stage) {
        return DealStageResponse.builder()
                .id(stage.getId())
                .name(stage.getName())
                .sortOrder(stage.getSortOrder())
                .won(stage.isWon())
                .lost(stage.isLost())
                .defaultProbability(stage.getDefaultProbability())
                .build();
    }
}

