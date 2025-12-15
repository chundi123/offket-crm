package com.offket.reportservice.dto;

import com.offket.reportservice.model.WidgetType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WidgetResponse {

    private Long id;
    private Long dashboardId;
    private WidgetType widgetType;
    private String title;
    private String dataSource;
    private Integer xPosition;
    private Integer yPosition;
    private Integer width;
    private Integer height;
    private Map<String, Object> config;
    private Map<String, Object> data;
    private Integer refreshIntervalSeconds;
    private Boolean isVisible;
    private Instant createdAt;
    private Instant updatedAt;
}

