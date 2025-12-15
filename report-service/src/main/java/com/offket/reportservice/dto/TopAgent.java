package com.offket.reportservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopAgent {
    private Long userId;
    private String userName;
    private Long ticketsResolved;
    private Double averageResolutionTimeHours;
    private Double satisfactionScore;
}

