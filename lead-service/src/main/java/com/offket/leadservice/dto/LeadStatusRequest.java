package com.offket.leadservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LeadStatusRequest {
    @NotBlank
    @Size(max = 128)
    private String name;

    private boolean defaultStatus;

    private boolean active = true;

    private int sortOrder = 0;
}

