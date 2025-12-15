package com.offket.dealservice.service.impl;

import com.offket.dealservice.dto.RevenueRequest;
import com.offket.dealservice.dto.RevenueResponse;
import com.offket.dealservice.exception.ResourceNotFoundException;
import com.offket.dealservice.model.Deal;
import com.offket.dealservice.model.DealRevenue;
import com.offket.dealservice.repository.DealRepository;
import com.offket.dealservice.repository.DealRevenueRepository;
import com.offket.dealservice.service.RevenueService;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RevenueServiceImpl implements RevenueService {

    private final DealRepository dealRepository;
    private final DealRevenueRepository revenueRepository;

    @Override
    @Transactional
    public RevenueResponse add(Long dealId, RevenueRequest request) {
        Deal deal = dealRepository.findActiveById(dealId)
                .orElseThrow(() -> new ResourceNotFoundException("Deal not found"));
        DealRevenue revenue = DealRevenue.builder()
                .deal(deal)
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .recognizedDate(request.getRecognizedDate())
                .note(request.getNote())
                .build();
        DealRevenue saved = revenueRepository.save(revenue);
        return toResponse(saved);
    }

    @Override
    public List<RevenueResponse> listByDeal(Long dealId) {
        Deal deal = dealRepository.findActiveById(dealId)
                .orElseThrow(() -> new ResourceNotFoundException("Deal not found"));
        return revenueRepository.findByDeal(deal).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void delete(Long revenueId) {
        DealRevenue revenue = revenueRepository.findById(revenueId)
                .orElseThrow(() -> new ResourceNotFoundException("Revenue not found"));
        revenueRepository.delete(revenue);
    }

    private RevenueResponse toResponse(DealRevenue revenue) {
        return RevenueResponse.builder()
                .id(revenue.getId())
                .dealId(revenue.getDeal().getId())
                .amount(revenue.getAmount())
                .currency(revenue.getCurrency())
                .recognizedDate(revenue.getRecognizedDate())
                .note(revenue.getNote())
                .createdAt(revenue.getCreatedAt())
                .updatedAt(revenue.getUpdatedAt())
                .build();
    }
}

