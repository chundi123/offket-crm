package com.offket.leadservice.dto;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LeadResponse {
    private Long id;
    private String title;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String company;
    private BigDecimal valueAmount;
    private BigDecimal probability;
    private Long sourceId;
    private String sourceName;
    private Long statusId;
    private String statusName;
    private Long ownerUserId;
    private BigDecimal score;
    private String scoreReason;
    private String country;
    private String city;
    private String timezone;
    private String socialPlatform;
    private String socialHandle;
    private Instant createdAt;
    private Instant updatedAt;
}

