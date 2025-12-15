package com.offket.leadservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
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
@Table(name = "leads")
public class Lead extends BaseEntity {

    @Column(nullable = false, length = 256)
    private String title;

    @Column(nullable = false, length = 128)
    private String firstName;

    @Column(length = 128)
    private String lastName;

    @Column(length = 320)
    private String email;

    @Column(length = 32)
    private String phone;

    @Column(length = 256)
    private String company;

    @Column(precision = 16, scale = 2)
    @Builder.Default
    private BigDecimal valueAmount = BigDecimal.ZERO;

    @Column(precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal probability = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_id")
    private LeadSource source;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "status_id")
    private LeadStatus status;

    @Column(name = "owner_user_id")
    private Long ownerUserId;

    @Column(name = "score", precision = 5, scale = 2)
    private BigDecimal score;

    @Column(name = "score_reason", length = 512)
    private String scoreReason;

    @Column(length = 64)
    private String country;

    @Column(length = 128)
    private String city;

    @Column(length = 32)
    private String timezone;

    @Column(length = 64)
    private String socialPlatform;

    @Column(length = 128)
    private String socialHandle;

    @Builder.Default
    @Column(nullable = false)
    private boolean deleted = false;
}

