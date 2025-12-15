package com.offket.leadservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LeadSourceRequest {
    @NotBlank
    @Size(max = 128)
    private String name;

    @Size(max = 512)
    private String description;

    private boolean active = true;
}

