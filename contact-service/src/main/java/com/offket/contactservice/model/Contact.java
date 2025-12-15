package com.offket.contactservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "contacts", indexes = {
    @Index(name = "idx_contacts_email", columnList = "email"),
    @Index(name = "idx_contacts_phone", columnList = "phone"),
    @Index(name = "idx_contacts_status", columnList = "status"),
    @Index(name = "idx_contacts_owner", columnList = "owner_user_id"),
    @Index(name = "idx_contacts_lead", columnList = "lead_id"),
    @Index(name = "idx_contacts_deal", columnList = "deal_id"),
    @Index(name = "idx_contacts_org", columnList = "organization_id"),
    @Index(name = "idx_contacts_team", columnList = "team_id")
})
public class Contact extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(unique = true)
    private String email;

    @Column(length = 20)
    private String phone;

    @Column(length = 20)
    private String mobile;

    @Column(columnDefinition = "TEXT")
    private String address;

    @Column(length = 100)
    private String city;

    @Column(length = 100)
    private String state;

    @Column(name = "postal_code", length = 20)
    private String postalCode;

    @Column(length = 100)
    private String country;

    @Column(length = 255)
    private String company;

    @Column(name = "job_title", length = 100)
    private String jobTitle;

    @Column(length = 500)
    private String website;

    @Column(length = 100)
    private String industry;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ContactStatus status = ContactStatus.ACTIVE;

    @Column(name = "owner_user_id")
    private Long ownerUserId;

    @Column(name = "lead_id")
    private Long leadId;

    @Column(name = "deal_id")
    private Long dealId;

    @Column(name = "organization_id")
    private Long organizationId;

    @Column(name = "team_id")
    private Long teamId;

    @Column(name = "created_by")
    private Long createdBy;

    @OneToMany(mappedBy = "contact", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ContactInteraction> interactions = new ArrayList<>();
}

