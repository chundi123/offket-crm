package com.offket.dealservice.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DealStageResponse {
    private Long id;
    private String name;
    private int sortOrder;
    private boolean won;
    private boolean lost;
    private double defaultProbability;
}

