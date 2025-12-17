package com.offket.crm.serviceimpl;

import com.offket.crm.model.*;
import com.offket.crm.repository.LeadRepository;
import com.offket.crm.repository.DealRepository;
import com.offket.crm.repository.TaskRepository;
import com.offket.crm.repository.TicketRepository;
import com.offket.crm.repository.UserRepository;
import com.offket.crm.service.SecurityService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import com.offket.crm.exception.ResourceNotFoundException;

@Service
public class SecurityServiceImpl implements SecurityService {

    private final UserRepository userRepository;
    private final LeadRepository leadRepository;
    private final DealRepository dealRepository;
    private final TaskRepository taskRepository;
    private final TicketRepository ticketRepository;

    public SecurityServiceImpl(UserRepository userRepository,
                              LeadRepository leadRepository,
                              DealRepository dealRepository,
                              TaskRepository taskRepository,
                              TicketRepository ticketRepository) {
        this.userRepository = userRepository;
        this.leadRepository = leadRepository;
        this.dealRepository = dealRepository;
        this.taskRepository = taskRepository;
        this.ticketRepository = ticketRepository;
    }

    @Override
    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null || "anonymousUser".equals(auth.getName())) {
            throw new AccessDeniedException("No authentication found");
        }
        
        try {
            return userRepository.findByEmail(auth.getName())
                    .orElseThrow(() -> new AccessDeniedException("User not found: " + auth.getName()));
        } catch (Exception e) {
            throw new AccessDeniedException("Failed to retrieve current user: " + e.getMessage());
        }
    }

    @Override
    public boolean isAdmin() {
        User user = getCurrentUser();
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            return false;
        }
        return user.getRoles().stream()
                .anyMatch(role -> "ADMIN".equals(role.getName()) || "SUPER_ADMIN".equals(role.getName()));
    }
    
    @Override
    public boolean isSuperAdmin() {
        User user = getCurrentUser();
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            return false;
        }
        return user.getRoles().stream()
                .anyMatch(role -> "SUPER_ADMIN".equals(role.getName()));
    }

    @Override
    public boolean isSales() {
        User user = getCurrentUser();
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            return false;
        }
        return user.getRoles().stream()
                .anyMatch(role -> "SALES".equals(role.getName()) || "SALE".equals(role.getName()));
    }

    @Override
    public boolean isSupport() {
        User user = getCurrentUser();
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            return false;
        }
        return user.getRoles().stream()
                .anyMatch(role -> "SUPPORT".equals(role.getName()));
    }

    @Override
    public boolean isAdmin(User user) {
        if (user == null || user.getRoles() == null || user.getRoles().isEmpty()) {
            return false;
        }
        return user.getRoles().stream()
                .anyMatch(role -> "ADMIN".equals(role.getName()) || "SUPER_ADMIN".equals(role.getName()));
    }

    @Override
    public boolean isSales(User user) {
        if (user == null || user.getRoles() == null || user.getRoles().isEmpty()) {
            return false;
        }
        return user.getRoles().stream()
                .anyMatch(role -> "SALES".equals(role.getName()) || "SALE".equals(role.getName()));
    }

    @Override
    public boolean isSupport(User user) {
        if (user == null || user.getRoles() == null || user.getRoles().isEmpty()) {
            return false;
        }
        return user.getRoles().stream()
                .anyMatch(role -> "SUPPORT".equals(role.getName()));
    }

    @Override
    public boolean isLeadOwner(Long leadId) {
        User currentUser = getCurrentUser();
        Lead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found: " + leadId));
        
        if (isAdmin(currentUser)) {
            // Admin can access leads in their admin context
            Long adminContextId = getAdminContextId(currentUser);
            if (adminContextId == null) {
                // SUPER_ADMIN can access all
                return true;
            }
            
            // Check if lead belongs to admin's context
            Long leadCreatorAdminId = lead.getLeadCreator() != null ? 
                getAdminContextId(lead.getLeadCreator()) : null;
            Long leadAssigneeAdminId = lead.getAssignedTo() != null ? 
                getAdminContextId(lead.getAssignedTo()) : null;
            
            return adminContextId.equals(leadCreatorAdminId) || 
                   (leadAssigneeAdminId != null && adminContextId.equals(leadAssigneeAdminId));
        }
        
        // Sales can ONLY access leads they created
        return lead.getLeadCreator() != null && lead.getLeadCreator().getId().equals(currentUser.getId());
    }

    @Override
    public boolean isDealOwner(Long dealId) {
        User currentUser = getCurrentUser();
        Deal deal = dealRepository.findById(dealId)
                .orElseThrow(() -> new ResourceNotFoundException("Deal not found: " + dealId));
        
        if (isAdmin(currentUser)) {
            // Admin can access deals in their admin context
            Long adminContextId = getAdminContextId(currentUser);
            if (adminContextId == null) {
                // SUPER_ADMIN can access all
                return true;
            }
            
            // Check if deal owner belongs to admin's context
            Long dealOwnerAdminId = deal.getOwner() != null ? 
                getAdminContextId(deal.getOwner()) : null;
            
            return adminContextId.equals(dealOwnerAdminId);
        }
        
        return deal.getOwner() != null && deal.getOwner().getId().equals(currentUser.getId());
    }

    @Override
    public boolean isTaskAssignee(Long taskId) {
        User currentUser = getCurrentUser();
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + taskId));
        
        if (isAdmin(currentUser)) {
            // Admin can access tasks in their admin context
            Long adminContextId = getAdminContextId(currentUser);
            if (adminContextId == null) {
                // SUPER_ADMIN can access all
                return true;
            }
            
            // Check if task creator belongs to admin's context
            if (task.getCreatedBy() != null) {
                User taskCreator = userRepository.findById(task.getCreatedBy())
                    .orElse(null);
                if (taskCreator != null) {
                    Long taskCreatorAdminId = getAdminContextId(taskCreator);
                    return adminContextId.equals(taskCreatorAdminId);
                }
            }
            return false;
        }
        
        // Users can ONLY access tasks they created
        return task.getCreatedBy() != null && task.getCreatedBy().equals(currentUser.getId());
    }

    @Override
    public boolean isTicketAssignee(Long ticketId) {
        User currentUser = getCurrentUser();
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new EntityNotFoundException("Ticket not found: " + ticketId));
        
        if (isAdmin(currentUser)) {
            // Admin can access tickets in their admin context
            Long adminContextId = getAdminContextId(currentUser);
            if (adminContextId == null) {
                // SUPER_ADMIN can access all
                return true;
            }
            
            // Check if ticket assignee belongs to admin's context
            if (ticket.getAssignedTo() != null) {
                Long ticketAssigneeAdminId = getAdminContextId(ticket.getAssignedTo());
                return adminContextId.equals(ticketAssigneeAdminId);
            }
            return false;
        }
        
        // Support can ONLY access tickets they are assigned to or created
        if (ticket.getAssignedTo() != null && ticket.getAssignedTo().getId().equals(currentUser.getId())) {
            return true;
        }
        return ticket.getCreatedBy() != null && ticket.getCreatedBy().equals(currentUser.getId());
    }

    @Override
    public void validateLeadAccess(Long leadId) {
        if (!isLeadOwner(leadId)) {
            throw new AccessDeniedException("You don't have permission to access this lead");
        }
    }

    @Override
    public void validateDealAccess(Long dealId) {
        if (!isDealOwner(dealId)) {
            throw new AccessDeniedException("You don't have permission to access this deal");
        }
    }

    @Override
    public void validateTaskAccess(Long taskId) {
        if (!isTaskAssignee(taskId)) {
            throw new AccessDeniedException("You don't have permission to access this task");
        }
    }

    @Override
    public void validateTicketAccess(Long ticketId) {
        if (!isTicketAssignee(ticketId)) {
            throw new AccessDeniedException("You don't have permission to access this ticket");
        }
    }

    @Override
    public boolean canConvertLead(Long leadId) {
        // Admins can always convert leads
        if (isAdmin()) {
            return true;
        }
        
        // Sales users can convert leads they own
        if (isSales()) {
            Lead lead = leadRepository.findById(leadId)
                    .orElseThrow(() -> new EntityNotFoundException("Lead not found: " + leadId));
            
            // Check if lead is already converted
            if (LeadStatus.CONVERTED.equals(lead.getStatus())) {
                return false;
            }
            
            // Check if user is the creator or assignee
            User currentUser = getCurrentUser();
            return lead.getLeadCreator().getId().equals(currentUser.getId()) ||
                   (lead.getAssignedTo() != null && lead.getAssignedTo().getId().equals(currentUser.getId()));
        }
        
        // Support users cannot convert leads
        return false;
    }
    
    @Override
    public Long getAdminContextId() {
        User currentUser = getCurrentUser();
        return getAdminContextId(currentUser);
    }
    
    @Override
    public Long getAdminContextId(User user) {
        if (user == null) {
            return null;
        }
        
        // SUPER_ADMIN has no admin context (can access all)
        if (isSuperAdmin()) {
            return null;
        }
        
        // ADMIN users are their own admin context
        if (isAdmin(user)) {
            return user.getId();
        }
        
        // SALES/SUPPORT users belong to their parent admin
        return user.getParentAdminId();
    }
    
    @Override
    public boolean canAccessAdminContext(Long adminId) {
        if (adminId == null) {
            return false;
        }
        
        // SUPER_ADMIN can access all contexts
        if (isSuperAdmin()) {
            return true;
        }
        
        Long currentAdminContextId = getAdminContextId();
        
        // Can only access own admin context
        return currentAdminContextId != null && currentAdminContextId.equals(adminId);
    }
    
    @Override
    public java.util.List<Long> getAdminContextUserIds() {
        User currentUser = getCurrentUser();
        Long adminContextId = getAdminContextId(currentUser);
        
        if (adminContextId == null) {
            // SUPER_ADMIN - return all user IDs (or empty list for filtering)
            return java.util.Collections.emptyList();
        }
        
        // Get admin user
        User admin = userRepository.findById(adminContextId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found: " + adminContextId));
        
        // Get all users under this admin (including the admin itself)
        java.util.List<User> contextUsers = userRepository.findByParentAdminId(adminContextId);
        java.util.List<Long> userIds = new java.util.ArrayList<>();
        userIds.add(adminContextId); // Include admin itself
        
        // Add all sales/support users under this admin
        for (User user : contextUsers) {
            userIds.add(user.getId());
        }
        
        return userIds;
    }
}