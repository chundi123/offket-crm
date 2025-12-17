package com.offket.crm.serviceimpl;

import com.offket.crm.dto.PageResponse;
import com.offket.crm.dto.deal.AiDealProbabilityDto;
import com.offket.crm.dto.deal.DealRequest;
import com.offket.crm.dto.deal.DealResponse;
import com.offket.crm.exception.ResourceNotFoundException;
import com.offket.crm.model.*;
import com.offket.crm.repository.AiDealProbabilityRepository;
import com.offket.crm.repository.DealPipelineStageRepository;
import com.offket.crm.repository.DealRepository;
import com.offket.crm.repository.LeadRepository;
import com.offket.crm.repository.UserRepository;
import com.offket.crm.service.AiDealProbabilityService;
import com.offket.crm.service.DealService;
import com.offket.crm.service.NotificationService;
import com.offket.crm.service.SecurityService;
import com.offket.crm.service.AuditLogService;
import com.offket.crm.util.AuditLogHelper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DealServiceImpl implements DealService {

    private final DealRepository dealRepository;
    private final DealPipelineStageRepository dealPipelineStageRepository;
    private final AiDealProbabilityRepository aiDealProbabilityRepository;
    private final UserRepository userRepository;
    private final LeadRepository leadRepository;
    private final NotificationService notificationService;
    private final SecurityService securityService;
    private final AiDealProbabilityService aiDealProbabilityService;
    private final AuditLogService auditLogService;

    public DealServiceImpl(DealRepository dealRepository,
                          DealPipelineStageRepository dealPipelineStageRepository,
                          AiDealProbabilityRepository aiDealProbabilityRepository,
                          UserRepository userRepository,
                          LeadRepository leadRepository,
                          NotificationService notificationService,
                          SecurityService securityService,
                          AiDealProbabilityService aiDealProbabilityService,
                          AuditLogService auditLogService) {
        this.dealRepository = dealRepository;
        this.dealPipelineStageRepository = dealPipelineStageRepository;
        this.aiDealProbabilityRepository = aiDealProbabilityRepository;
        this.userRepository = userRepository;
        this.leadRepository = leadRepository;
        this.notificationService = notificationService;
        this.securityService = securityService;
        this.aiDealProbabilityService = aiDealProbabilityService;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DealResponse> listDeals(Pageable pageable) {
        User currentUser = securityService.getCurrentUser();
        if (currentUser == null) {
            throw new AccessDeniedException("User not authenticated");
        }
        
        Page<Deal> deals;
        
        try {
            if (securityService.isAdmin(currentUser)) {
                // Admin can see all deals in their admin context
                java.util.List<Long> adminContextUserIds = securityService.getAdminContextUserIds();
                if (adminContextUserIds.isEmpty()) {
                    // SUPER_ADMIN - can see all deals
                    deals = dealRepository.findAll(pageable);
                } else {
                    // Regular ADMIN - see only deals from their admin context
                    deals = dealRepository.findByAdminContextUserIds(adminContextUserIds, pageable);
                }
            } else if (securityService.isSales(currentUser)) {
                // Sales can see their own deals
                if (currentUser.getId() == null) {
                    throw new AccessDeniedException("User ID is missing");
                }
                deals = dealRepository.findByOwnerId(currentUser.getId(), pageable);
            } else {
                // Support has no access to deals
                throw new AccessDeniedException("Support users cannot access deals");
            }
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(DealServiceImpl.class)
                .error("Error fetching deals: {}", e.getMessage(), e);
            throw e;
        }
        
        return new PageResponse<DealResponse>(
            deals.getContent().stream()
                .filter(deal -> deal != null)
                .map(deal -> {
                    try {
                        return DealResponse.from(deal);
                    } catch (Exception e) {
                        org.slf4j.LoggerFactory.getLogger(DealServiceImpl.class)
                            .warn("Failed to convert deal {} to response: {}", deal.getId(), e.getMessage());
                        return null;
                    }
                })
                .filter(response -> response != null)
                .collect(java.util.stream.Collectors.toList()),
            deals.getNumber(),
            deals.getSize(),
            deals.getTotalElements(),
            deals.getTotalPages()
        );
    }

    @Override
    public DealResponse getDeal(Long id) {
        securityService.validateDealAccess(id);
        Deal deal = findDealOrThrow(id);
        return DealResponse.from(deal);
    }

    @Override
    public DealResponse createDeal(DealRequest dealRequest) {
        User currentUser = securityService.getCurrentUser();
        
        // Only sales and admin can create deals (typically through lead conversion)
        if (!securityService.isSales(currentUser) && !securityService.isAdmin(currentUser)) {
            throw new AccessDeniedException("Only sales and admin users can create deals");
        }
        
        Deal deal = new Deal();
        deal.setTitle(dealRequest.getTitle());
        deal.setAmount(dealRequest.getAmount() != null ? dealRequest.getAmount() : java.math.BigDecimal.ZERO);
        
        // Set stage - use provided stage or default to PROSPECTING
        if (dealRequest.getStage() != null && !dealRequest.getStage().isEmpty()) {
            try {
                deal.setStage(DealStage.valueOf(dealRequest.getStage().toUpperCase()));
            } catch (IllegalArgumentException e) {
                // If invalid stage, default to PROSPECTING
                deal.setStage(DealStage.PROSPECTING);
            }
        } else {
            deal.setStage(DealStage.PROSPECTING);
        }
        
        // Set pipeline stage if provided
        if (dealRequest.getPipelineStageId() != null) {
            DealPipelineStage pipelineStage = dealPipelineStageRepository.findById(dealRequest.getPipelineStageId())
                    .orElseThrow(() -> new ResourceNotFoundException("Pipeline stage not found with id: " + dealRequest.getPipelineStageId()));
            deal.setPipelineStage(pipelineStage);
            
            // Update deal stage to match pipeline stage if stage wasn't explicitly set
            if (dealRequest.getStage() == null || dealRequest.getStage().isEmpty()) {
                deal.setStage(mapPipelineStageToDealStage(pipelineStage));
            }
        }
        
        // Set owner - admin can assign to any user in their context, others are assigned to themselves
        if (dealRequest.getOwnerId() != null && securityService.isAdmin(currentUser)) {
            User owner = userRepository.findById(dealRequest.getOwnerId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + dealRequest.getOwnerId()));
            
            // Validate that owner is in admin's context
            if (!securityService.canAccessAdminContext(owner.getId())) {
                throw new AccessDeniedException("Cannot assign deal to user outside your admin context");
            }
            
            deal.setOwner(owner);
        } else {
            deal.setOwner(currentUser);
        }
        
        // Set source lead if provided
        if (dealRequest.getLeadId() != null) {
            Lead lead = leadRepository.findById(dealRequest.getLeadId())
                    .orElseThrow(() -> new ResourceNotFoundException("Lead not found with id: " + dealRequest.getLeadId()));
            deal.setLead(lead);
        }

        Deal saved = dealRepository.save(deal);
        
        // Log audit trail
        AuditLogHelper.logCreate("DEAL", saved.getId(), saved, auditLogService, securityService);
        
        // Calculate AI probability for the new deal
        aiDealProbabilityService.updateDealProbability(saved);

        // 🔔 notify owner
        if (saved.getOwner() != null && saved.getOwner().getId() != null) {
            notificationService.notifyDealAssigned(
                    saved.getOwner().getId(),
                    saved.getId(),
                    saved.getTitle()
            );
        }
        
        // Notify all admins if created by sales (not admin)
        if (!securityService.isAdmin(currentUser)) {
            String creatorName = currentUser.getUsername() != null ? currentUser.getUsername() : currentUser.getEmail();
            notificationService.notifyAdmins(
                "New Deal Created",
                creatorName + " created a new deal: " + saved.getTitle(),
                "DEAL",
                saved.getId()
            );
        }
        
        return DealResponse.from(saved);
    }

    @Override
    public DealResponse updateDeal(Long id, DealRequest dealRequest) {
        securityService.validateDealAccess(id);
        Deal existing = findDealOrThrow(id);
        
        // Check if deal is WON or LOST (read-only)
        if (DealStage.CLOSED_WON.equals(existing.getStage()) || DealStage.CLOSED_LOST.equals(existing.getStage())) {
            throw new IllegalStateException("Cannot update a WON or LOST deal");
        }
        
        User currentUser = securityService.getCurrentUser();
        Long oldOwnerId = existing.getOwner() != null ? existing.getOwner().getId() : null;

        // Store old deal state for audit logging
        Deal oldDeal = new Deal();
        oldDeal.setId(existing.getId());
        oldDeal.setTitle(existing.getTitle());
        oldDeal.setAmount(existing.getAmount());
        oldDeal.setStage(existing.getStage());
        if (existing.getOwner() != null) {
            oldDeal.setOwner(existing.getOwner());
        }

        existing.setTitle(dealRequest.getTitle());
        existing.setAmount(dealRequest.getAmount());
        
        // Update pipeline stage if provided
        if (dealRequest.getPipelineStageId() != null) {
            DealPipelineStage pipelineStage = dealPipelineStageRepository.findById(dealRequest.getPipelineStageId())
                    .orElseThrow(() -> new ResourceNotFoundException("Pipeline stage not found with id: " + dealRequest.getPipelineStageId()));
            existing.setPipelineStage(pipelineStage);
            
            // Update deal stage to match pipeline stage
            existing.setStage(mapPipelineStageToDealStage(pipelineStage));
        }

        if (dealRequest.getLeadId() != null) {
            Lead lead = leadRepository.findById(dealRequest.getLeadId())
                    .orElseThrow(() -> new ResourceNotFoundException("Lead not found with id: " + dealRequest.getLeadId()));
            existing.setLead(lead);
        }

        // Only admin can re-assign deals
        if (dealRequest.getOwnerId() != null && securityService.isAdmin(currentUser)) {
            User owner = userRepository.findById(dealRequest.getOwnerId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + dealRequest.getOwnerId()));
            
            // Validate that owner is in admin's context
            if (!securityService.canAccessAdminContext(owner.getId())) {
                throw new AccessDeniedException("Cannot assign deal to user outside your admin context");
            }
            
            existing.setOwner(owner);
        }

        Deal saved = dealRepository.save(existing);
        
        // Log audit trail
        AuditLogHelper.logUpdate("DEAL", saved.getId(), oldDeal, saved, auditLogService, securityService);
        
        // Recalculate AI probability after update
        aiDealProbabilityService.updateDealProbability(saved);

        // 🔔 notify only if owner changed
        User newOwner = saved.getOwner();
        if (newOwner != null && !newOwner.getId().equals(oldOwnerId)) {
            notificationService.notifyDealAssigned(
                    newOwner.getId(),
                    saved.getId(),
                    saved.getTitle()
            );
        }

        return DealResponse.from(saved);
    }

    @Override
    public void deleteDeal(Long id) {
        // Only admin can delete deals
        User currentUser = securityService.getCurrentUser();
        if (!securityService.isAdmin(currentUser)) {
            throw new AccessDeniedException("Only admin users can delete deals");
        }
        
        securityService.validateDealAccess(id);
        Deal existing = findDealOrThrow(id);
        
        // Log audit trail before deletion
        AuditLogHelper.logDelete("DEAL", id, existing, auditLogService, securityService);
        
        // Delete associated AI probabilities
        aiDealProbabilityRepository.deleteByDeal(existing);
        
        dealRepository.delete(existing);
    }

    @Override
    public DealResponse updateDealStage(Long id, DealStage stage) {
        securityService.validateDealAccess(id);
        Deal deal = findDealOrThrow(id);
        
        User currentUser = securityService.getCurrentUser();
        
        // Check if trying to modify WON/LOST deal and user is not admin
        if ((DealStage.CLOSED_WON.equals(deal.getStage()) || DealStage.CLOSED_LOST.equals(deal.getStage())) 
            && !securityService.isAdmin(currentUser)) {
            throw new AccessDeniedException("Only admin users can modify WON or LOST deals");
        }
        
        // Only sales and admin can update deal stage
        if (!securityService.isSales(currentUser) && !securityService.isAdmin(currentUser)) {
            throw new AccessDeniedException("Only sales and admin users can update deal stage");
        }
        
        // Zoho-level operational flow: Validate stage transition
        DealStage currentStage = deal.getStage();
        if (!isValidDealStageTransition(currentStage, stage)) {
            throw new IllegalStateException(
                String.format("Invalid deal stage transition from %s to %s", currentStage, stage)
            );
        }
        
        deal.setStage(stage);
        Deal saved = dealRepository.save(deal);
        
        // Recalculate AI probability after stage change
        aiDealProbabilityService.updateDealProbability(saved);
        
        // Zoho-level automation: Trigger workflow actions based on stage
        if (DealStage.CLOSED_WON.equals(stage)) {
            notificationService.notifyDealWon(saved.getId(), saved.getTitle());
            // Could add: Update revenue metrics, create invoice, etc.
        } else if (DealStage.CLOSED_LOST.equals(stage)) {
            // Notify deal owner about lost deal
            if (saved.getOwner() != null && saved.getOwner().getId() != null) {
                notificationService.notifyDealFollowUp(saved.getOwner().getId(), saved.getId(), saved.getTitle());
            }
            // Could add: Update analytics, mark related lead as lost, etc.
        }
        
        return DealResponse.from(saved);
    }

    @Override
    public DealResponse updateDealPipelineStage(Long id, Long pipelineStageId) {
        securityService.validateDealAccess(id);
        Deal deal = findDealOrThrow(id);
        
        User currentUser = securityService.getCurrentUser();
        
        // Check if trying to modify WON/LOST deal and user is not admin
        if ((DealStage.CLOSED_WON.equals(deal.getStage()) || DealStage.CLOSED_LOST.equals(deal.getStage())) 
            && !securityService.isAdmin(currentUser)) {
            throw new AccessDeniedException("Only admin users can modify WON or LOST deals");
        }
        
        // Only sales and admin can update deal pipeline stage
        if (!securityService.isSales(currentUser) && !securityService.isAdmin(currentUser)) {
            throw new AccessDeniedException("Only sales and admin users can update deal pipeline stage");
        }
        
        DealPipelineStage pipelineStage = dealPipelineStageRepository.findById(pipelineStageId)
                .orElseThrow(() -> new ResourceNotFoundException("Pipeline stage not found with id: " + pipelineStageId));
        
        deal.setPipelineStage(pipelineStage);
        // Update deal stage to match pipeline stage
        deal.setStage(mapPipelineStageToDealStage(pipelineStage));
        
        Deal saved = dealRepository.save(deal);
        
        // Recalculate AI probability after pipeline stage change
        aiDealProbabilityService.updateDealProbability(saved);
        
        // Trigger notifications for WON deals
        if (DealStage.CLOSED_WON.equals(deal.getStage())) {
            notificationService.notifyDealWon(saved.getId(), saved.getTitle());
        }
        
        return DealResponse.from(saved);
    }

    @Override
    public DealResponse assignDealToUser(Long dealId, Long userId) {
        securityService.validateDealAccess(dealId);
        Deal deal = findDealOrThrow(dealId);
        
        // Only admin can assign deals
        User currentUser = securityService.getCurrentUser();
        if (!securityService.isAdmin(currentUser)) {
            throw new AccessDeniedException("Only admin users can assign deals");
        }
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        
        // Verify user is in admin's context
        Long adminContextId = securityService.getAdminContextId(currentUser);
        if (adminContextId != null) {
            Long userAdminId = securityService.getAdminContextId(user);
            if (!adminContextId.equals(userAdminId)) {
                throw new AccessDeniedException("Cannot assign deal to user outside your admin context");
            }
        }
        
        deal.setOwner(user);
        
        Deal saved = dealRepository.save(deal);
        
        // Recalculate AI probability after assignment
        aiDealProbabilityService.updateDealProbability(saved);

        // 🔔 notify assignee
        notificationService.notifyDealAssigned(
                user.getId(),
                saved.getId(),
                saved.getTitle()
        );

        return DealResponse.from(saved);
    }
    
    // Deal Pipeline Stages Implementation
    @Override
    public List<DealPipelineStage> getAllPipelineStages() {
        return dealPipelineStageRepository.findAllByOrderByOrderIndexAsc();
    }
    
    @Override
    public List<DealPipelineStage> getActivePipelineStages() {
        return dealPipelineStageRepository.findByIsActiveTrueOrderByOrderIndexAsc();
    }
    
    @Override
    public DealPipelineStage getPipelineStageById(Long id) {
        return dealPipelineStageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pipeline stage not found with id: " + id));
    }
    
    @Override
    public DealPipelineStage createPipelineStage(DealPipelineStage pipelineStage) {
        User currentUser = securityService.getCurrentUser();
        if (!securityService.isAdmin(currentUser)) {
            throw new AccessDeniedException("Only admin users can create pipeline stages");
        }
        return dealPipelineStageRepository.save(pipelineStage);
    }
    
    @Override
    public DealPipelineStage updatePipelineStage(Long id, DealPipelineStage pipelineStage) {
        User currentUser = securityService.getCurrentUser();
        if (!securityService.isAdmin(currentUser)) {
            throw new AccessDeniedException("Only admin users can update pipeline stages");
        }
        
        DealPipelineStage existing = dealPipelineStageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pipeline stage not found with id: " + id));
        
        existing.setName(pipelineStage.getName());
        existing.setDescription(pipelineStage.getDescription());
        existing.setOrderIndex(pipelineStage.getOrderIndex());
        existing.setWinProbability(pipelineStage.getWinProbability());
        existing.setIsActive(pipelineStage.getIsActive());
        
        return dealPipelineStageRepository.save(existing);
    }
    
    @Override
    public void deletePipelineStage(Long id) {
        User currentUser = securityService.getCurrentUser();
        if (!securityService.isAdmin(currentUser)) {
            throw new AccessDeniedException("Only admin users can delete pipeline stages");
        }
        
        DealPipelineStage existing = dealPipelineStageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pipeline stage not found with id: " + id));
        
        dealPipelineStageRepository.delete(existing);
    }
    
    // Revenue Tracking Implementation
    @Override
    public BigDecimal getTotalRevenue() {
        List<Deal> wonDeals = dealRepository.findByStage(DealStage.CLOSED_WON);
        return wonDeals.stream()
                .map(Deal::getAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public BigDecimal getRevenueByPeriod(LocalDate startDate, LocalDate endDate) {
        List<Deal> deals = dealRepository.findByStageAndCreatedAtBetween(
                DealStage.CLOSED_WON, 
                startDate.atStartOfDay(), 
                endDate.atStartOfDay().plusDays(1).minusSeconds(1));
        
        return deals.stream()
                .map(Deal::getAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public Map<String, BigDecimal> getRevenueByStage() {
        List<Deal> wonDeals = dealRepository.findByStage(DealStage.CLOSED_WON);
        
        return wonDeals.stream()
                .collect(Collectors.groupingBy(
                        deal -> deal.getPipelineStage() != null ? deal.getPipelineStage().getName() : "Unknown",
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                Deal::getAmount,
                                BigDecimal::add)));
    }

    @Override
    public Map<String, BigDecimal> getRevenueByOwner() {
        List<Deal> wonDeals = dealRepository.findByStage(DealStage.CLOSED_WON);
        
        return wonDeals.stream()
                .filter(deal -> deal.getOwner() != null)
                .collect(Collectors.groupingBy(
                        deal -> deal.getOwner().getUsername(),
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                Deal::getAmount,
                                BigDecimal::add)));
    }

    @Override
    public Map<LocalDate, BigDecimal> getRevenueForecast(int months) {
        Map<LocalDate, BigDecimal> forecast = new HashMap<>();
        LocalDate currentDate = LocalDate.now();
        
        // Initialize forecast with zeros
        for (int i = 0; i < months; i++) {
            LocalDate month = currentDate.plusMonths(i);
            forecast.put(month.withDayOfMonth(1), BigDecimal.ZERO);
        }
        
        // Get all deals with AI probabilities
        List<Deal> openDeals = dealRepository.findByStageNotIn(
                List.of(DealStage.CLOSED_WON, DealStage.CLOSED_LOST));
        
        // Calculate weighted forecast
        for (Deal deal : openDeals) {
            if (deal.getAmount() != null && deal.getAiDealProbability() != null 
                    && deal.getAiDealProbability().getProbability() != null) {
                
                BigDecimal probability = deal.getAiDealProbability().getProbability().divide(BigDecimal.valueOf(100));
                BigDecimal weightedValue = deal.getAmount().multiply(probability);
                
                // Add to current month's forecast
                LocalDate monthKey = currentDate.withDayOfMonth(1);
                BigDecimal currentValue = forecast.getOrDefault(monthKey, BigDecimal.ZERO);
                forecast.put(monthKey, currentValue.add(weightedValue));
            }
        }
        
        return forecast;
    }
    
    @Override
    public AiDealProbabilityDto getDealProbability(Long dealId) {
        Deal deal = findDealOrThrow(dealId);
        return aiDealProbabilityService.calculateDealProbability(deal);
    }
    
    @Override
    public void recalculateAllDealProbabilities() {
        // Only admin can recalculate all probabilities
        User currentUser = securityService.getCurrentUser();
        if (!securityService.isAdmin(currentUser)) {
            throw new AccessDeniedException("Only admin users can recalculate all deal probabilities");
        }
        
        List<Deal> allDeals = dealRepository.findAll();
        for (Deal deal : allDeals) {
            aiDealProbabilityService.updateDealProbability(deal);
        }
    }
    
    @Override
    public AiDealProbabilityDto calculateDealProbability(Deal deal) {
        return aiDealProbabilityService.calculateDealProbability(deal);
    }
    
    // Deal Stage Automation Implementation
    @Override
    public void automateDealStage(Deal deal) {
        // If deal is already closed, don't automate
        if (DealStage.CLOSED_WON.equals(deal.getStage()) || DealStage.CLOSED_LOST.equals(deal.getStage())) {
            return;
        }

        // If deal has a pipeline stage with high win probability (>90%), move to CLOSED_WON
        DealPipelineStage pipelineStage = deal.getPipelineStage();
        if (pipelineStage != null && pipelineStage.getWinProbability() != null
                && pipelineStage.getWinProbability().compareTo(BigDecimal.valueOf(90)) >= 0) {
            deal.setStage(DealStage.CLOSED_WON);
            dealRepository.save(deal);
            notificationService.notifyDealWon(deal.getId(), deal.getTitle());
            return;
        }

        // If deal hasn't been updated in 30 days, send reminder notification
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        if (deal.getUpdatedAt() != null && deal.getUpdatedAt().isBefore(thirtyDaysAgo)) {
            notificationService.notifyDealStale(deal.getId(), deal.getTitle());
        }
    }

    @Override
    public void processDealStageTransitions() {
        // Get all open deals
        List<Deal> openDeals = dealRepository.findByStageNotIn(List.of(DealStage.CLOSED_WON, DealStage.CLOSED_LOST));

        // Process automation for each deal
        for (Deal deal : openDeals) {
            automateDealStage(deal);
        }
    }

    // ---------- helpers ----------
    
    private Deal findDealOrThrow(Long id) {
        return dealRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Deal not found with id: " + id));
    }
    
    /**
     * Zoho-level operational flow: Validate deal stage transitions
     * Ensures proper workflow progression through pipeline stages
     */
    private boolean isValidDealStageTransition(DealStage current, DealStage newStage) {
        // Same stage is always valid
        if (current == newStage) {
            return true;
        }
        
        // Once closed (WON/LOST), only admin can change (handled above)
        if (current == DealStage.CLOSED_WON || current == DealStage.CLOSED_LOST) {
            return false; // Admin check is done above, this prevents non-admin changes
        }
        
        // Valid forward transitions (can skip stages forward, but not backward)
        // PROSPECTING -> any stage
        if (current == DealStage.PROSPECTING) {
            return true; // Can go to any stage from prospecting
        }
        
        // QUALIFICATION -> NEEDS_ANALYSIS, VALUE_PROPOSITION, PROPOSAL, NEGOTIATION, or CLOSED
        if (current == DealStage.QUALIFICATION) {
            return newStage != DealStage.PROSPECTING;
        }
        
        // NEEDS_ANALYSIS -> VALUE_PROPOSITION, PROPOSAL, NEGOTIATION, or CLOSED
        if (current == DealStage.NEEDS_ANALYSIS) {
            return newStage != DealStage.PROSPECTING && newStage != DealStage.QUALIFICATION;
        }
        
        // VALUE_PROPOSITION -> PROPOSAL, NEGOTIATION, or CLOSED
        if (current == DealStage.VALUE_PROPOSITION) {
            return newStage == DealStage.PROPOSAL || 
                   newStage == DealStage.NEGOTIATION || 
                   newStage == DealStage.CLOSED_WON || 
                   newStage == DealStage.CLOSED_LOST;
        }
        
        // PROPOSAL -> NEGOTIATION or CLOSED
        if (current == DealStage.PROPOSAL) {
            return newStage == DealStage.NEGOTIATION || 
                   newStage == DealStage.CLOSED_WON || 
                   newStage == DealStage.CLOSED_LOST;
        }
        
        // NEGOTIATION -> CLOSED only
        if (current == DealStage.NEGOTIATION) {
            return newStage == DealStage.CLOSED_WON || newStage == DealStage.CLOSED_LOST;
        }
        
        return false;
    }
    
    private DealStage mapPipelineStageToDealStage(DealPipelineStage pipelineStage) {
        switch (pipelineStage.getName().toUpperCase()) {
            case "PROSPECTING":
                return DealStage.PROSPECTING;
            case "QUALIFICATION":
                return DealStage.QUALIFICATION;
            case "NEEDS ANALYSIS":
                return DealStage.NEEDS_ANALYSIS;
            case "VALUE PROPOSITION":
                return DealStage.VALUE_PROPOSITION;
            case "PROPOSAL":
                return DealStage.PROPOSAL;
            case "NEGOTIATION":
                return DealStage.NEGOTIATION;
            case "CLOSED WON":
                return DealStage.CLOSED_WON;
            case "CLOSED LOST":
                return DealStage.CLOSED_LOST;
            default:
                return DealStage.PROSPECTING;
        }
    }
}