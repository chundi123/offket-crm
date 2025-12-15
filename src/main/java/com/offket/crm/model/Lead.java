package com.offket.crm.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = false, exclude = {"aiLeadScore", "assignedTo", "leadCreator", "contact"})
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "leads")
@ToString(exclude = {"aiLeadScore", "assignedTo", "leadCreator", "contact"})
public class Lead extends BaseEntity {

    @Column(nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    private LeadSource source;

    private BigDecimal amountEstimate;

    @Enumerated(EnumType.STRING)
    private LeadStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contact_id")
    private Contact contact;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to_id")
    private User assignedTo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id", nullable = false)
    private User leadCreator;
    
    @OneToOne(mappedBy = "lead", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private AiLeadScore aiLeadScore;
    
    // Getter method for compatibility
    public String getTitle() { return title; }
    public User getLeadCreator() { return leadCreator; }
    public Contact getContact() { return contact; }
    public User getAssignedTo() { return assignedTo; }
}