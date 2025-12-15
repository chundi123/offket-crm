package com.offket.dealservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "deals")
public class Deal extends BaseEntity {

    @Column(nullable = false, length = 256)
    private String name;

    @Column(length = 256)
    private String accountName;

    @Column(nullable = false, precision = 16, scale = 2)
    private BigDecimal amount;

    @Builder.Default
    @Column(nullable = false, length = 8)
    private String currency = "USD";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stage_id", nullable = false)
    private DealStage stage;

    @Column(name = "owner_user_id")
    private Long ownerUserId;

    private LocalDate expectedCloseDate;

    @Builder.Default
    @Column(nullable = false, length = 32)
    private String forecastCategory = "PIPELINE"; // PIPELINE | BEST_CASE | COMMIT | CLOSED

    @Column(precision = 5, scale = 2)
    private BigDecimal aiCloseProbability;

    @Column(length = 512)
    private String aiReason;

    @Builder.Default
    @Column(nullable = false)
    private boolean deleted = false;
}

