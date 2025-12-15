package com.offket.dealservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealStageRequest {

    @NotBlank
    @Size(max = 128)
    private String name;

    private int sortOrder = 0;

    private boolean won = false;

    private boolean lost = false;

    private double defaultProbability = 0.0;
}

