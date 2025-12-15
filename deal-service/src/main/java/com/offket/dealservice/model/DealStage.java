package com.offket.dealservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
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
@Table(name = "deal_stages")
public class DealStage extends BaseEntity {

    @Column(nullable = false, unique = true, length = 128)
    private String name;

    @Builder.Default
    @Column(nullable = false)
    private int sortOrder = 0;

    @Builder.Default
    @Column(nullable = false)
    private boolean won = false;

    @Builder.Default
    @Column(nullable = false)
    private boolean lost = false;

    @Builder.Default
    @Column(nullable = false)
    private double defaultProbability = 0.0;
}

