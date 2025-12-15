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
        if (isAdmin()) {
            return true;
        }
        
        User currentUser = getCurrentUser();
        Lead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found: " + leadId));
        
        return lead.getLeadCreator().getId().equals(currentUser.getId()) ||
               (lead.getAssignedTo() != null && lead.getAssignedTo().getId().equals(currentUser.getId()));
    }

    @Override
    public boolean isDealOwner(Long dealId) {
        if (isAdmin()) {
            return true;
        }
        
        User currentUser = getCurrentUser();
        Deal deal = dealRepository.findById(dealId)
                .orElseThrow(() -> new ResourceNotFoundException("Deal not found: " + dealId));
        
        return deal.getOwner().getId().equals(currentUser.getId());
    }

    @Override
    public boolean isTaskAssignee(Long taskId) {
        if (isAdmin()) {
            return true;
        }
        
        User currentUser = getCurrentUser();
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + taskId));
        
        return task.getAssignedTo().getId().equals(currentUser.getId());
    }

    @Override
    public boolean isTicketAssignee(Long ticketId) {
        if (isAdmin()) {
            return true;
        }
        
        User currentUser = getCurrentUser();
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new EntityNotFoundException("Ticket not found: " + ticketId));
        
        return ticket.getAssignedTo().getId().equals(currentUser.getId());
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
}