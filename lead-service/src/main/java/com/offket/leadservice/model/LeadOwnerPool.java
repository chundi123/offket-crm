package com.offket.leadservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;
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
@Table(name = "lead_owner_pool")
public class LeadOwnerPool extends BaseEntity {

    @Column(name = "owner_user_id", nullable = false, unique = true)
    private Long ownerUserId;

    @Builder.Default
    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "last_assigned_at")
    private Instant lastAssignedAt;
}

