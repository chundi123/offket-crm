package com.offket.reportservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "dashboard_widgets", indexes = {
    @Index(name = "idx_widgets_dashboard", columnList = "dashboard_id"),
    @Index(name = "idx_widgets_type", columnList = "widgetType")
})
public class DashboardWidget extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dashboard_id", nullable = false)
    private Dashboard dashboard;

    @Enumerated(EnumType.STRING)
    @Column(name = "widget_type", nullable = false)
    private WidgetType widgetType;

    @Column(nullable = false)
    private String title;

    @Column(name = "data_source", nullable = false)
    private String dataSource; // e.g., "SALES_REVENUE", "TICKET_VOLUME"

    @Column(name = "x_position")
    private Integer xPosition;

    @Column(name = "y_position")
    private Integer yPosition;

    @Column(name = "width")
    private Integer width;

    @Column(name = "height")
    private Integer height;

    @Column(columnDefinition = "JSON")
    private String config; // Widget-specific configuration

    @Column(columnDefinition = "JSON")
    private String data; // Cached widget data

    @Column(name = "refresh_interval_seconds")
    private Integer refreshIntervalSeconds;

    @Column(name = "is_visible")
    @Builder.Default
    private Boolean isVisible = true;
}

