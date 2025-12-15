package com.offket.reportservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardRequest {

    @NotBlank(message = "Name is required")
    private String name;

    private String description;

    private Long userId;

    private Long organizationId;

    private Long teamId;

    private Boolean isPublic;

    private Boolean isDefault;

    private Object layout;

    private List<WidgetRequest> widgets;
}

