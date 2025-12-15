package com.offket.dealservice.service.impl;

import com.offket.dealservice.dto.DealRequest;
import com.offket.dealservice.dto.DealResponse;
import com.offket.dealservice.dto.DealUpdateRequest;
import com.offket.dealservice.exception.ResourceNotFoundException;
import com.offket.dealservice.model.Deal;
import com.offket.dealservice.model.DealStage;
import com.offket.dealservice.repository.DealRepository;
import com.offket.dealservice.repository.DealStageRepository;
import com.offket.dealservice.service.AiDealProbabilityService;
import com.offket.dealservice.service.DealMapper;
import com.offket.dealservice.service.DealService;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DealServiceImpl implements DealService {

    private final DealRepository dealRepository;
    private final DealStageRepository stageRepository;
    private final DealMapper dealMapper;
    private final AiDealProbabilityService aiDealProbabilityService;

    @Override
    @Transactional
    public DealResponse create(DealRequest request) {
        DealStage stage = resolveStage(request.getStageId());
        Deal deal = dealMapper.toEntity(request, stage);
        aiDealProbabilityService.score(deal);
        Deal saved = dealRepository.save(deal);
        return dealMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DealResponse update(Long id, DealUpdateRequest request) {
        Deal deal = dealRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Deal not found"));
        DealStage stage = resolveStage(request.getStageId());
        dealMapper.updateEntity(deal, request, stage);
        aiDealProbabilityService.score(deal);
        Deal saved = dealRepository.save(deal);
        return dealMapper.toResponse(saved);
    }

    @Override
    public DealResponse get(Long id) {
        Deal deal = dealRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Deal not found"));
        return dealMapper.toResponse(deal);
    }

    @Override
    public List<DealResponse> list() {
        return dealRepository.findAllActive().stream()
                .map(dealMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Deal deal = dealRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Deal not found"));
        deal.setDeleted(true);
        dealRepository.save(deal);
    }

    private DealStage resolveStage(Long stageId) {
        return stageRepository.findById(stageId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage not found"));
    }
}

