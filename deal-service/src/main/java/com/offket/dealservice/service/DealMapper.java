package com.offket.dealservice.service;

import com.offket.dealservice.dto.DealRequest;
import com.offket.dealservice.dto.DealResponse;
import com.offket.dealservice.dto.DealUpdateRequest;
import com.offket.dealservice.model.Deal;
import com.offket.dealservice.model.DealStage;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class DealMapper {

    public Deal toEntity(DealRequest request, DealStage stage) {
        return Deal.builder()
                .name(request.getName())
                .accountName(request.getAccountName())
                .amount(request.getAmount())
                .currency(Optional.ofNullable(request.getCurrency()).orElse("USD"))
                .stage(stage)
                .ownerUserId(request.getOwnerUserId())
                .expectedCloseDate(request.getExpectedCloseDate())
                .forecastCategory(Optional.ofNullable(request.getForecastCategory()).orElse("PIPELINE"))
                .build();
    }

    public void updateEntity(Deal deal, DealUpdateRequest request, DealStage stage) {
        deal.setName(request.getName());
        deal.setAccountName(request.getAccountName());
        deal.setAmount(request.getAmount());
        deal.setCurrency(Optional.ofNullable(request.getCurrency()).orElse("USD"));
        deal.setStage(stage);
        deal.setOwnerUserId(request.getOwnerUserId());
        deal.setExpectedCloseDate(request.getExpectedCloseDate());
        deal.setForecastCategory(Optional.ofNullable(request.getForecastCategory()).orElse("PIPELINE"));
    }

    public DealResponse toResponse(Deal deal) {
        return DealResponse.builder()
                .id(deal.getId())
                .name(deal.getName())
                .accountName(deal.getAccountName())
                .amount(deal.getAmount())
                .currency(deal.getCurrency())
                .stageId(deal.getStage() != null ? deal.getStage().getId() : null)
                .stageName(deal.getStage() != null ? deal.getStage().getName() : null)
                .stageOrder(deal.getStage() != null ? deal.getStage().getSortOrder() : 0)
                .ownerUserId(deal.getOwnerUserId())
                .expectedCloseDate(deal.getExpectedCloseDate())
                .forecastCategory(deal.getForecastCategory())
                .aiCloseProbability(deal.getAiCloseProbability())
                .aiReason(deal.getAiReason())
                .createdAt(deal.getCreatedAt())
                .updatedAt(deal.getUpdatedAt())
                .build();
    }
}

