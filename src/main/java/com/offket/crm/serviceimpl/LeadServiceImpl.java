package com.offket.crm.serviceimpl;

import com.offket.crm.dto.lead.AiLeadScoreDto;
import com.offket.crm.dto.lead.LeadRequest;
import com.offket.crm.dto.lead.LeadResponse;
import com.offket.crm.dto.PageResponse;
import com.offket.crm.dto.deal.DealResponse;
import com.offket.crm.dto.WebFormRequest;
import com.offket.crm.model.*;
import com.offket.crm.repository.AiLeadScoreRepository;
import com.offket.crm.repository.LeadRepository;
import com.offket.crm.repository.UserRepository;
import com.offket.crm.repository.DealRepository;
import com.offket.crm.service.AiLeadScoringService;
import com.offket.crm.service.AiDealProbabilityService;
import com.offket.crm.service.LeadService;
import com.offket.crm.service.NotificationService;
import com.offket.crm.service.SecurityService;
import com.offket.crm.service.AuditLogService;
import com.offket.crm.util.AuditLogHelper;
import jakarta.persistence.EntityNotFoundException;

import com.offket.crm.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class LeadServiceImpl implements LeadService {

    private final LeadRepository leadRepository;
    private final AiLeadScoreRepository aiLeadScoreRepository;
    private final UserRepository userRepository;
    private final DealRepository dealRepository;
    private final NotificationService notificationService;
    private final SecurityService securityService;
    private final AiLeadScoringService aiLeadScoringService;
    private final AiDealProbabilityService aiDealProbabilityService;
    private final AuditLogService auditLogService;

    public LeadServiceImpl(LeadRepository leadRepository,
                           AiLeadScoreRepository aiLeadScoreRepository,
                           UserRepository userRepository,
                           DealRepository dealRepository,
                           NotificationService notificationService,
                           SecurityService securityService,
                           AiLeadScoringService aiLeadScoringService,
                           AiDealProbabilityService aiDealProbabilityService,
                           AuditLogService auditLogService) {
        this.leadRepository = leadRepository;
        this.aiLeadScoreRepository = aiLeadScoreRepository;
        this.userRepository = userRepository;
        this.dealRepository = dealRepository;
        this.notificationService = notificationService;
        this.securityService = securityService;
        this.aiLeadScoringService = aiLeadScoringService;
        this.aiDealProbabilityService = aiDealProbabilityService;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LeadResponse> listLeads(Pageable pageable) {
        User currentUser = securityService.getCurrentUser();
        if (currentUser == null) {
            throw new AccessDeniedException("User not authenticated");
        }
        
        Page<Lead> leads;

        try {
            if (securityService.isAdmin(currentUser)) {
                // Admin can see all leads in their admin context
                java.util.List<Long> adminContextUserIds = securityService.getAdminContextUserIds();
                if (adminContextUserIds.isEmpty()) {
                    // SUPER_ADMIN - can see all leads
                    leads = leadRepository.findAll(pageable);
                } else {
                    // Regular ADMIN - see only leads from their admin context
                    leads = leadRepository.findByAdminContextUserIds(adminContextUserIds, pageable);
                }
            } else if (securityService.isSales(currentUser)) {
                // Sales can ONLY see leads they created
                Long userId = currentUser.getId();
                if (userId == null) {
                    throw new IllegalStateException("User ID is null");
                }
                leads = leadRepository.findByLeadCreatorId(userId, pageable);
            } else {
                // Support has no access to leads
                throw new AccessDeniedException("Support users cannot access leads");
            }
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(LeadServiceImpl.class)
                .error("Error fetching leads: {}", e.getMessage(), e);
            throw e;
        }
        
        try {
            List<LeadResponse> leadResponses = leads.getContent().stream()
                .filter(java.util.Objects::nonNull)
                .map(lead -> {
                    try {
                        return LeadResponse.from(lead);
                    } catch (Exception e) {
                        org.slf4j.LoggerFactory.getLogger(LeadServiceImpl.class)
                            .error("Error converting lead to LeadResponse for lead ID {}: {}", 
                                lead != null ? lead.getId() : "null", e.getMessage(), e);
                        return null;
                    }
                })
                .filter(java.util.Objects::nonNull)
                .collect(java.util.stream.Collectors.toList());
            
            return new PageResponse<LeadResponse>(
                leadResponses,
                leads.getNumber(),
                leads.getSize(),
                leads.getTotalElements(),
                leads.getTotalPages()
            );
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(LeadServiceImpl.class)
                .error("Error processing leads response: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override
    public LeadResponse getLead(Long id) {
        securityService.validateLeadAccess(id);
        Lead lead = getLeadById(id);
        return LeadResponse.from(lead);
    }

    @Override
    public LeadResponse createLead(LeadRequest leadRequest) {
        User currentUser = securityService.getCurrentUser();
        
        // Only sales and admin can create leads
        if (!securityService.isSales(currentUser) && !securityService.isAdmin(currentUser)) {
            throw new AccessDeniedException("Only sales and admin users can create leads");
        }
        
        Lead lead = new Lead();
        lead.setTitle(leadRequest.getTitle());
        if (leadRequest.getSource() != null) {
            try {
                lead.setSource(com.offket.crm.model.LeadSource.valueOf(leadRequest.getSource()));
            } catch (IllegalArgumentException e) {
                // Handle invalid source
            }
        }
        lead.setAmountEstimate(leadRequest.getAmountEstimate());
        lead.setStatus(LeadStatus.NEW);
        lead.setCreatedBy(currentUser.getId());
        lead.setLeadCreator(currentUser);
        
        // If assignedTo is specified and user is admin, assign to that user
        if (leadRequest.getAssignedToId() != null && securityService.isAdmin(currentUser)) {
            User assignee = userRepository.findById(leadRequest.getAssignedToId())
                    .orElseThrow(() -> new EntityNotFoundException("User not found: " + leadRequest.getAssignedToId()));
            
            // Validate that assignee is in admin's context
            if (!securityService.canAccessAdminContext(assignee.getId())) {
                throw new AccessDeniedException("Cannot assign lead to user outside your admin context");
            }
            
            lead.setAssignedTo(assignee);
        } else {
            // Otherwise assign to creator
            lead.setAssignedTo(currentUser);
        }
        
        Lead saved = leadRepository.save(lead);
        
        // Log audit trail
        AuditLogHelper.logCreate("LEAD", saved.getId(), saved, auditLogService, securityService);
        
        // Calculate AI score for the new lead
        aiLeadScoringService.updateLeadScore(saved);

        // Notify assigned user
        if (saved.getAssignedTo() != null && saved.getAssignedTo().getId() != null) {
            notificationService.notifyLeadAssigned(
                    saved.getAssignedTo().getId(),
                    saved.getId(),
                    saved.getTitle()
            );
        }
        
        // Notify all admins if created by sales/support (not admin)
        if (!securityService.isAdmin(currentUser)) {
            String creatorName = currentUser.getUsername() != null ? currentUser.getUsername() : currentUser.getEmail();
            notificationService.notifyAdmins(
                "New Lead Created",
                creatorName + " created a new lead: " + saved.getTitle(),
                "LEAD",
                saved.getId()
            );
        }
        
        return LeadResponse.from(saved);
    }

    @Override
    public LeadResponse updateLead(Long id, LeadRequest leadRequest) {
        securityService.validateLeadAccess(id);
        Lead lead = getLeadById(id);
        
        // Check if lead is already converted (read-only)
        if (LeadStatus.CONVERTED.equals(lead.getStatus())) {
            throw new IllegalStateException("Cannot update a converted lead");
        }
        
        // Only sales and admin can update leads, and only before conversion
        User currentUser = securityService.getCurrentUser();
        if (!securityService.isSales(currentUser) && !securityService.isAdmin(currentUser)) {
            throw new AccessDeniedException("Only sales and admin users can update leads");
        }
        
        lead.setTitle(leadRequest.getTitle());
        if (leadRequest.getSource() != null) {
            try {
                lead.setSource(com.offket.crm.model.LeadSource.valueOf(leadRequest.getSource()));
            } catch (IllegalArgumentException e) {
                // Handle invalid source
            }
        }
        lead.setAmountEstimate(leadRequest.getAmountEstimate());
        
        // Store old assignee ID before potential reassignment
        Long oldAssigneeId = lead.getAssignedTo() != null ? lead.getAssignedTo().getId() : null;
        
        // Store old lead state for audit logging
        Lead oldLead = new Lead();
        oldLead.setId(lead.getId());
        oldLead.setTitle(lead.getTitle());
        oldLead.setSource(lead.getSource());
        oldLead.setAmountEstimate(lead.getAmountEstimate());
        oldLead.setStatus(lead.getStatus());
        if (lead.getAssignedTo() != null) {
            oldLead.setAssignedTo(lead.getAssignedTo());
        }
        
        // Only admin can re-assign leads
        if (leadRequest.getAssignedToId() != null && securityService.isAdmin(currentUser)) {
            User assignee = userRepository.findById(leadRequest.getAssignedToId())
                    .orElseThrow(() -> new EntityNotFoundException("User not found: " + leadRequest.getAssignedToId()));
            
            // Validate that assignee is in admin's context
            if (!securityService.canAccessAdminContext(assignee.getId())) {
                throw new AccessDeniedException("Cannot assign lead to user outside your admin context");
            }
            
            lead.setAssignedTo(assignee);
        }
        
        Lead saved = leadRepository.save(lead);
        
        // Log audit trail
        AuditLogHelper.logUpdate("LEAD", saved.getId(), oldLead, saved, auditLogService, securityService);
        
        // Recalculate AI score after update
        aiLeadScoringService.updateLeadScore(saved);

        // Notify assigned user if changed
        if (saved.getAssignedTo() != null && saved.getAssignedTo().getId() != null &&
            (oldAssigneeId == null || !oldAssigneeId.equals(saved.getAssignedTo().getId()))) {
            notificationService.notifyLeadAssigned(
                    saved.getAssignedTo().getId(),
                    saved.getId(),
                    saved.getTitle()
            );
        }

        return LeadResponse.from(saved);
    }

    @Override
    public void deleteLead(Long id) {
        securityService.validateLeadAccess(id);
        Lead lead = getLeadById(id);
        
        // Check if lead is already converted
        if (LeadStatus.CONVERTED.equals(lead.getStatus())) {
            throw new IllegalStateException("Cannot delete a converted lead");
        }
        
        User currentUser = securityService.getCurrentUser();
        // Sales can only delete their own leads that are not converted
        if (securityService.isSales(currentUser) && !lead.getLeadCreator().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Sales users can only delete their own leads");
        }
        
        // Support cannot delete leads
        if (securityService.isSupport(currentUser)) {
            throw new AccessDeniedException("Support users cannot delete leads");
        }
        
        // Log audit trail before deletion
        AuditLogHelper.logDelete("LEAD", id, lead, auditLogService, securityService);
        
        // Delete associated AI scores
        aiLeadScoreRepository.deleteByLead(lead);
        
        leadRepository.deleteById(id);
    }

    @Override
    public LeadResponse assignLeadToUser(Long leadId, Long userId) {
        securityService.validateLeadAccess(leadId);
        Lead lead = getLeadById(leadId);
        
        // Only admin can assign leads
        User currentUser = securityService.getCurrentUser();
        if (!securityService.isAdmin(currentUser)) {
            throw new AccessDeniedException("Only admin users can assign leads");
        }
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));

        lead.setAssignedTo(user);
        Lead saved = leadRepository.save(lead);
        
        // Recalculate AI score after assignment
        aiLeadScoringService.updateLeadScore(saved);

        // 🔔 notify assignee
        notificationService.notifyLeadAssigned(
                user.getId(),
                saved.getId(),
                saved.getTitle()
        );

        return LeadResponse.from(saved);
    }

    @Override
    public LeadResponse updateLeadStatus(Long leadId, LeadStatus status) {
        securityService.validateLeadAccess(leadId);
        Lead lead = getLeadById(leadId);
        
        // Only sales and admin can update lead status
        User currentUser = securityService.getCurrentUser();
        if (!securityService.isSales(currentUser) && !securityService.isAdmin(currentUser)) {
            throw new AccessDeniedException("Only sales and admin users can update lead status");
        }
        
        lead.setStatus(status);
        Lead saved = leadRepository.save(lead);
        
        // Recalculate AI score after status change
        aiLeadScoringService.updateLeadScore(saved);
        
        return LeadResponse.from(saved);
    }
    
    @Override
    @Transactional
    public DealResponse convertLeadToDeal(Long leadId, String performedBy) {
        // Check if conversion is allowed
        if (securityService != null && !securityService.canConvertLead(leadId)) {
            throw new AccessDeniedException("You don't have permission to convert this lead");
        }
        
        Lead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Lead not found: " + leadId));
        
        // Check if lead is already converted
        if (LeadStatus.CONVERTED.equals(lead.getStatus())) {
            throw new IllegalStateException("Lead is already converted");
        }
        
        User currentUser = securityService.getCurrentUser();
        if (currentUser == null) {
            throw new AccessDeniedException("User not authenticated");
        }
        
        // Zoho-level operational flow: Create/Update Contact first
        Contact contact = lead.getContact();
        if (contact == null && lead.getContact() == null) {
            // Create contact from lead data if contact doesn't exist
            // Note: This assumes Lead has contact fields - if not, we'll use existing contact creation logic
            // For now, we'll proceed with deal creation and link contact later if needed
        }
        
        // Create deal from lead - Zoho-level comprehensive data transfer
        Deal deal = new Deal();
        deal.setTitle(lead.getTitle());
        deal.setAmount(lead.getAmountEstimate() != null ? lead.getAmountEstimate() : java.math.BigDecimal.ZERO);
        deal.setStage(DealStage.PROSPECTING); // Default stage for converted leads
        deal.setOwner(lead.getAssignedTo() != null ? lead.getAssignedTo() : currentUser);
        deal.setLead(lead); // Maintain link to original lead
        
        // Set contact if lead has a contact
        if (lead.getContact() != null) {
            deal.setContactId(lead.getContact().getId());
        }
        
        Deal savedDeal = dealRepository.save(deal);
        
        // Mark lead as converted
        lead.setStatus(LeadStatus.CONVERTED);
        Lead savedLead = leadRepository.save(lead);
        
        // Recalculate AI score after conversion
        if (aiLeadScoringService != null) {
            aiLeadScoringService.updateLeadScore(savedLead);
        }
        
        // Calculate AI deal probability for the new deal - Zoho-level automation
        try {
            aiDealProbabilityService.updateDealProbability(savedDeal);
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(LeadServiceImpl.class)
                .warn("Failed to calculate deal probability during conversion: {}", e.getMessage());
        }
        
        // Send notifications - Zoho-level notification flow
        if (notificationService != null) {
            try {
                // Notify the deal owner
                if (savedDeal.getOwner() != null) {
                    notificationService.notifyLeadConverted(
                        savedDeal.getOwner().getId(),
                        savedLead.getId(),
                        savedLead.getTitle()
                    );
                }
                
                // Notify admin if different from owner
                if (securityService.isAdmin(currentUser) && 
                    savedDeal.getOwner() != null && 
                    !savedDeal.getOwner().getId().equals(currentUser.getId())) {
                    notificationService.notifyLeadConverted(
                        currentUser.getId(),
                        savedLead.getId(),
                        savedLead.getTitle()
                    );
                }
            } catch (Exception e) {
                org.slf4j.LoggerFactory.getLogger(LeadServiceImpl.class)
                    .warn("Failed to send conversion notifications: {}", e.getMessage());
            }
        }
        
        return DealResponse.from(savedDeal);
    }
    
    @Override
    public LeadResponse createLeadFromWebForm(WebFormRequest request) {
        Lead lead = new Lead();
        lead.setTitle("Web Form Lead: " + request.getName());
        lead.setStatus(LeadStatus.NEW);
        
        // Set other properties from the web form request
        // This is a simplified implementation
        if (request.getSource() != null) {
            try {
                lead.setSource(com.offket.crm.model.LeadSource.valueOf(request.getSource()));
            } catch (IllegalArgumentException e) {
                // Handle invalid source
            }
        }
        
        Lead saved = leadRepository.save(lead);
        
        // Calculate AI score for the new lead
        aiLeadScoringService.updateLeadScore(saved);
        
        return LeadResponse.from(saved);
    }
    
    @Override
    public AiLeadScoreDto getLeadScore(Long leadId) {
        Lead lead = getLeadById(leadId);
        return aiLeadScoringService.scoreLead(lead);
    }
    
    @Override
    public void recalculateAllLeadScores() {
        // Only admin can recalculate all scores
        User currentUser = securityService.getCurrentUser();
        if (!securityService.isAdmin(currentUser)) {
            throw new AccessDeniedException("Only admin users can recalculate all lead scores");
        }
        
        List<Lead> allLeads = leadRepository.findAll();
        for (Lead lead : allLeads) {
            aiLeadScoringService.updateLeadScore(lead);
        }
    }
    
    // Helper method to get lead by ID with proper error handling
    private Lead getLeadById(Long id) {
        return leadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found with id: " + id));
    }
}