package com.offket.crm.dto.lead;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import java.math.BigDecimal;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LeadRequest {
    @NotBlank
    private String title;
    
    private String source;
    
    @Positive
    private BigDecimal amountEstimate;
    
    private String status;
    
    @Positive
    private Long contactId;
    
    @Positive
    private Long assignedToId;
}