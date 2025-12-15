package com.offket.crm.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = false, exclude = {"owner", "lead", "pipelineStage", "aiDealProbability"})
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "deals")
@ToString(exclude = {"owner", "lead", "pipelineStage", "aiDealProbability"})
public class Deal extends BaseEntity {

    @Column(nullable = false)
    private String title;

    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private DealStage stage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pipeline_stage_id")
    private DealPipelineStage pipelineStage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lead_id")
    private Lead lead;

    @Column(name = "contact_id")
    private Long contactId;

    @Column(name = "organization_id")
    private Long organizationId;

    @Column(name = "team_id")
    private Long teamId;

    @Enumerated(EnumType.STRING)
    private Visibility visibility = Visibility.PRIVATE;

    @Column(name = "shared_with")
    private String sharedWith; // JSON array of user IDs
    
    @OneToOne(mappedBy = "deal", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private AiDealProbability aiDealProbability;
    
    // Getter methods for compatibility
    public String getTitle() { return title; }
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getValue() { return amount; }
    public DealStage getStage() { return stage; }
    public DealPipelineStage getPipelineStage() { return pipelineStage; }
    public User getOwner() { return owner; }
    public Lead getLead() { return lead; }
    public User getAssignedTo() { return owner; }
}