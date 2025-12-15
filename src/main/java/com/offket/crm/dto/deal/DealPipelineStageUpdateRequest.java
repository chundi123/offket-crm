package com.offket.crm.dto.deal;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DealPipelineStageUpdateRequest {
    @NotNull
    private Long pipelineStageId;
}