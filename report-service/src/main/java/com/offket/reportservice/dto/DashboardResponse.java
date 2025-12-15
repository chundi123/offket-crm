package com.offket.reportservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {

    private Long id;
    private String name;
    private String description;
    private Long userId;
    private Long organizationId;
    private Long teamId;
    private Boolean isPublic;
    private Boolean isDefault;
    private String layout;
    private List<WidgetResponse> widgets;
    private Instant createdAt;
    private Instant updatedAt;
}

