package com.offket.crm.dto.deal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.math.BigDecimal;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DealRequest {
    @NotBlank
    private String title;
    
    private BigDecimal amount;
    
    private String stage;
    
    private Long pipelineStageId;
    
    private Long ownerId;
    
    private Long leadId;
}