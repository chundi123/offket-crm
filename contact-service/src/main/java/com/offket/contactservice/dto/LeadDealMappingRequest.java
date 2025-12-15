package com.offket.contactservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeadDealMappingRequest {

    @NotNull(message = "Contact ID is required")
    private Long contactId;

    private Long leadId;

    private Long dealId;
}

