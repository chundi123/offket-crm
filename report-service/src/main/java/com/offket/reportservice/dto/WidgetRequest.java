package com.offket.reportservice.dto;

import com.offket.reportservice.model.WidgetType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WidgetRequest {

    @NotNull(message = "Widget type is required")
    private WidgetType widgetType;

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Data source is required")
    private String dataSource;

    private Integer xPosition;

    private Integer yPosition;

    private Integer width;

    private Integer height;

    private Map<String, Object> config;

    private Integer refreshIntervalSeconds;

    private Boolean isVisible;
}

