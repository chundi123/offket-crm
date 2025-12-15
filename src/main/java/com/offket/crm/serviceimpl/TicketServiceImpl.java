package com.offket.crm.serviceimpl;

import com.offket.crm.dto.PageResponse;
import com.offket.crm.dto.ticket.TicketRequest;
import com.offket.crm.dto.ticket.TicketResponse;
import com.offket.crm.model.*;
import com.offket.crm.repository.TicketRepository;
import com.offket.crm.repository.UserRepository;
import com.offket.crm.repository.ContactRepository;
import com.offket.crm.service.TicketService;
import com.offket.crm.service.NotificationService;
import com.offket.crm.service.SecurityService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TicketServiceImpl implements TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final ContactRepository contactRepository;
    private final NotificationService notificationService;
    private final SecurityService securityService;

    public TicketServiceImpl(TicketRepository ticketRepository,
                            UserRepository userRepository,
                            ContactRepository contactRepository,
                            NotificationService notificationService,
                            SecurityService securityService) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.contactRepository = contactRepository;
        this.notificationService = notificationService;
        this.securityService = securityService;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TicketResponse> listTickets(Pageable pageable) {
        User currentUser = securityService.getCurrentUser();
        if (currentUser == null) {
            throw new AccessDeniedException("User not authenticated");
        }
        
        Page<Ticket> tickets;
        
        try {
            if (securityService.isAdmin(currentUser)) {
                // Admin can see all tickets - @EntityGraph will eagerly load relations
                tickets = ticketRepository.findAll(pageable);
            } else if (securityService.isSupport(currentUser)) {
                // Support can see all tickets - @EntityGraph will eagerly load relations
                tickets = ticketRepository.findAll(pageable);
            } else {
                // Sales has no access to tickets
                throw new AccessDeniedException("Sales users cannot access tickets");
            }
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(TicketServiceImpl.class)
                .error("Error fetching tickets: {}", e.getMessage(), e);
            throw e;
        }
        
        try {
            List<TicketResponse> ticketResponses = tickets.getContent().stream()
                .filter(java.util.Objects::nonNull)
                .map(ticket -> {
                    try {
                        return TicketResponse.from(ticket);
                    } catch (Exception e) {
                        org.slf4j.LoggerFactory.getLogger(TicketServiceImpl.class)
                            .error("Error converting ticket to TicketResponse for ticket ID {}: {}", 
                                ticket != null ? ticket.getId() : "null", e.getMessage(), e);
                        return null;
                    }
                })
                .filter(java.util.Objects::nonNull)
                .collect(java.util.stream.Collectors.toList());
            
            return new PageResponse<TicketResponse>(
                ticketResponses,
                tickets.getNumber(),
                tickets.getSize(),
                tickets.getTotalElements(),
                tickets.getTotalPages()
            );
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(TicketServiceImpl.class)
                .error("Error processing tickets response: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override
    public TicketResponse getTicket(Long id) {
        securityService.validateTicketAccess(id);
        Ticket ticket = getTicketById(id);
        return TicketResponse.from(ticket);
    }

    @Override
    public TicketResponse createTicket(TicketRequest ticketRequest) {
        User currentUser = securityService.getCurrentUser();
        
        // Only support and admin can create tickets
        if (!securityService.isSupport(currentUser) && !securityService.isAdmin(currentUser)) {
            throw new AccessDeniedException("Only support and admin users can create tickets");
        }
        
        Ticket ticket = new Ticket();
        
        // Generate unique ticket number
        String ticketNumber = generateTicketNumber();
        ticket.setTicketNumber(ticketNumber);
        
        ticket.setSubject(ticketRequest.getSubject());
        ticket.setDescription(ticketRequest.getDescription());
        ticket.setStatus(TicketStatus.OPEN);
        TicketPriority priority = TicketPriority.MEDIUM;
        if (ticketRequest.getPriority() != null) {
            try {
                priority = TicketPriority.valueOf(ticketRequest.getPriority());
            } catch (IllegalArgumentException e) {
                // Use default priority if invalid
            }
        }
        ticket.setPriority(priority);
        
        // Set SLA deadline based on priority
        setSLADeadline(ticket, priority);
        
        // Set customer/contact - try contactId first, then customerEmail
        if (ticketRequest.getContactId() != null) {
            Contact customer = contactRepository.findById(ticketRequest.getContactId())
                    .orElseThrow(() -> new EntityNotFoundException("Customer not found: " + ticketRequest.getContactId()));
            ticket.setCustomer(customer);
        } else if (ticketRequest.getCustomerEmail() != null && !ticketRequest.getCustomerEmail().trim().isEmpty()) {
            // Try to find contact by email
            try {
                java.util.Optional<Contact> customerOpt = contactRepository.findByEmail(ticketRequest.getCustomerEmail());
                if (customerOpt.isPresent()) {
                    ticket.setCustomer(customerOpt.get());
                }
                // If contact not found by email, we'll create ticket without customer (optional field)
            } catch (Exception e) {
                org.slf4j.LoggerFactory.getLogger(TicketServiceImpl.class)
                    .warn("Could not find contact by email {}: {}", ticketRequest.getCustomerEmail(), e.getMessage());
            }
        }
        
        // Set assignee - admin can assign to any user, others are assigned to themselves
        // Always ensure assignedTo is set (database requires it)
        if (ticketRequest.getAssignedToUserId() != null && securityService.isAdmin(currentUser)) {
            User assignee = userRepository.findById(ticketRequest.getAssignedToUserId())
                    .orElseThrow(() -> new EntityNotFoundException("User not found: " + ticketRequest.getAssignedToUserId()));
            ticket.setAssignedTo(assignee);
        } else {
            // Default to current user if not specified or user doesn't have permission to assign
            ticket.setAssignedTo(currentUser);
        }
        
        Ticket saved = ticketRepository.save(ticket);

        // Notify assigned user
        if (saved.getAssignedTo() != null && saved.getAssignedTo().getId() != null) {
            notificationService.notifyTicketAssigned(
                    saved.getAssignedTo().getId(),
                    saved.getId(),
                    saved.getSubject()
            );
        }
        
        return TicketResponse.from(saved);
    }

    @Override
    public TicketResponse updateTicket(Long id, TicketRequest ticketRequest) {
        securityService.validateTicketAccess(id);
        Ticket ticket = getTicketById(id);
        
        // Check if ticket is CLOSED (read-only unless admin)
        if (TicketStatus.CLOSED.equals(ticket.getStatus()) && !securityService.isAdmin()) {
            throw new IllegalStateException("Cannot update a CLOSED ticket");
        }
        
        User currentUser = securityService.getCurrentUser();
        Long oldAssigneeId = ticket.getAssignedTo() != null ? ticket.getAssignedTo().getId() : null;

        ticket.setSubject(ticketRequest.getSubject());
        ticket.setDescription(ticketRequest.getDescription());
        
        // Update status if provided
        if (ticketRequest.getStatus() != null && !ticketRequest.getStatus().trim().isEmpty()) {
            try {
                TicketStatus newStatus = TicketStatus.valueOf(ticketRequest.getStatus());
                ticket.setStatus(newStatus);
            } catch (IllegalArgumentException e) {
                // Keep existing status if invalid
                org.slf4j.LoggerFactory.getLogger(TicketServiceImpl.class)
                    .warn("Invalid ticket status: {}", ticketRequest.getStatus());
            }
        }
        
        TicketPriority oldPriority = ticket.getPriority();
        TicketPriority priority = oldPriority;
        if (ticketRequest.getPriority() != null) {
            try {
                priority = TicketPriority.valueOf(ticketRequest.getPriority());
            } catch (IllegalArgumentException e) {
                // Keep existing priority if invalid
            }
        }
        ticket.setPriority(priority);
        
        // Update SLA deadline if priority changed
        if (priority != oldPriority) {
            setSLADeadline(ticket, priority);
        }
        
        // Set customer/contact - try contactId first, then customerEmail
        if (ticketRequest.getContactId() != null) {
            Contact customer = contactRepository.findById(ticketRequest.getContactId())
                    .orElseThrow(() -> new EntityNotFoundException("Customer not found: " + ticketRequest.getContactId()));
            ticket.setCustomer(customer);
        } else if (ticketRequest.getCustomerEmail() != null && !ticketRequest.getCustomerEmail().trim().isEmpty()) {
            // Try to find contact by email
            try {
                java.util.Optional<Contact> customerOpt = contactRepository.findByEmail(ticketRequest.getCustomerEmail());
                if (customerOpt.isPresent()) {
                    ticket.setCustomer(customerOpt.get());
                }
            } catch (Exception e) {
                org.slf4j.LoggerFactory.getLogger(TicketServiceImpl.class)
                    .warn("Could not find contact by email {}: {}", ticketRequest.getCustomerEmail(), e.getMessage());
            }
        }
        
        // Only admin can re-assign tickets
        if (ticketRequest.getAssignedToUserId() != null && securityService.isAdmin(currentUser)) {
            User assignee = userRepository.findById(ticketRequest.getAssignedToUserId())
                    .orElseThrow(() -> new EntityNotFoundException("User not found: " + ticketRequest.getAssignedToUserId()));
            ticket.setAssignedTo(assignee);
        }
        
        Ticket saved = ticketRepository.save(ticket);

        // Notify assigned user if changed
        if (saved.getAssignedTo() != null && saved.getAssignedTo().getId() != null &&
            (oldAssigneeId == null || !oldAssigneeId.equals(saved.getAssignedTo().getId()))) {
            notificationService.notifyTicketAssigned(
                    saved.getAssignedTo().getId(),
                    saved.getId(),
                    saved.getSubject()
            );
        }

        return TicketResponse.from(saved);
    }

    @Override
    public void deleteTicket(Long id) {
        // No one can delete tickets (as per requirements)
        throw new AccessDeniedException("Tickets cannot be deleted");
    }

    @Override
    public TicketResponse updateTicketStatus(Long id, TicketStatus status) {
        securityService.validateTicketAccess(id);
        Ticket ticket = getTicketById(id);
        
        User currentUser = securityService.getCurrentUser();
        
        // Check if trying to modify CLOSED ticket and user is not admin
        if (TicketStatus.CLOSED.equals(ticket.getStatus()) && !securityService.isAdmin(currentUser)) {
            throw new AccessDeniedException("Only admin users can modify CLOSED tickets");
        }
        
        // Only support and admin can update ticket status
        if (!securityService.isSupport(currentUser) && !securityService.isAdmin(currentUser)) {
            throw new AccessDeniedException("Only support and admin users can update ticket status");
        }
        
        TicketStatus oldStatus = ticket.getStatus();
        ticket.setStatus(status);
        
        // Set closed timestamp if status is CLOSED
        if (TicketStatus.CLOSED.equals(status)) {
            ticket.setClosedAt(LocalDateTime.now());
        }
        
        // Set resolved timestamp if status is RESOLVED
        if (TicketStatus.RESOLVED.equals(status)) {
            ticket.setResolvedAt(LocalDateTime.now());
        }
        
        Ticket saved = ticketRepository.save(ticket);
        
        // Trigger notifications for CLOSED tickets
        if (TicketStatus.CLOSED.equals(status) && !TicketStatus.CLOSED.equals(oldStatus)) {
            notificationService.notifyTicketClosed(saved.getId(), saved.getSubject());
        }
        
        return TicketResponse.from(saved);
    }
    
    @Override
    public TicketResponse updateTicketPriority(Long id, TicketPriority priority) {
        securityService.validateTicketAccess(id);
        Ticket ticket = getTicketById(id);
        
        // Only support and admin can update ticket priority
        User currentUser = securityService.getCurrentUser();
        if (!securityService.isSupport(currentUser) && !securityService.isAdmin(currentUser)) {
            throw new AccessDeniedException("Only support and admin users can update ticket priority");
        }
        
        ticket.setPriority(priority);
        // Update SLA deadline based on new priority
        setSLADeadline(ticket, priority);
        Ticket saved = ticketRepository.save(ticket);
        return TicketResponse.from(saved);
    }
    
    @Override
    public TicketResponse assignTicketToUser(Long ticketId, Long userId) {
        securityService.validateTicketAccess(ticketId);
        
        // Only admin can assign tickets
        User currentUser = securityService.getCurrentUser();
        if (!securityService.isAdmin(currentUser)) {
            throw new AccessDeniedException("Only admin users can assign tickets");
        }
        
        Ticket ticket = getTicketById(ticketId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));

        ticket.setAssignedTo(user);
        Ticket saved = ticketRepository.save(ticket);

        // 🔔 notify assignee
        notificationService.notifyTicketAssigned(
                user.getId(),
                saved.getId(),
                saved.getSubject()
        );

        return TicketResponse.from(saved);
    }
    
    // Priority & Status management
    @Override
    public Map<TicketPriority, Integer> getTicketCountByPriority() {
        List<Ticket> allTickets = ticketRepository.findAll();
        return allTickets.stream()
                .collect(Collectors.groupingBy(
                        Ticket::getPriority,
                        Collectors.collectingAndThen(Collectors.counting(), Math::toIntExact)
                ));
    }
    
    @Override
    public Map<TicketStatus, Integer> getTicketCountByStatus() {
        List<Ticket> allTickets = ticketRepository.findAll();
        return allTickets.stream()
                .collect(Collectors.groupingBy(
                        Ticket::getStatus,
                        Collectors.collectingAndThen(Collectors.counting(), Math::toIntExact)
                ));
    }
    
    @Override
    public List<Ticket> getTicketsByPriority(TicketPriority priority) {
        return ticketRepository.findByPriority(priority);
    }
    
    @Override
    public List<Ticket> getTicketsByStatus(TicketStatus status) {
        return ticketRepository.findByStatus(status);
    }
    
    @Override
    public void bulkUpdateTicketStatus(List<Long> ticketIds, TicketStatus status) {
        User currentUser = securityService.getCurrentUser();
        if (!securityService.isAdmin(currentUser)) {
            throw new AccessDeniedException("Only admin users can perform bulk updates");
        }
        
        List<Ticket> tickets = ticketRepository.findAllById(ticketIds);
        for (Ticket ticket : tickets) {
            ticket.setStatus(status);
            if (TicketStatus.CLOSED.equals(status)) {
                ticket.setClosedAt(LocalDateTime.now());
            }
            if (TicketStatus.RESOLVED.equals(status)) {
                ticket.setResolvedAt(LocalDateTime.now());
            }
        }
        ticketRepository.saveAll(tickets);
    }
    
    @Override
    public void bulkUpdateTicketPriority(List<Long> ticketIds, TicketPriority priority) {
        User currentUser = securityService.getCurrentUser();
        if (!securityService.isAdmin(currentUser)) {
            throw new AccessDeniedException("Only admin users can perform bulk updates");
        }
        
        List<Ticket> tickets = ticketRepository.findAllById(ticketIds);
        for (Ticket ticket : tickets) {
            ticket.setPriority(priority);
            setSLADeadline(ticket, priority); // Reset SLA with new priority
        }
        ticketRepository.saveAll(tickets);
    }
    
    // Additional helper methods
    @Override
    public List<Ticket> getOverdueTickets() {
        LocalDateTime now = LocalDateTime.now();
        return ticketRepository.findByDueDateBeforeAndStatusNot(now, TicketStatus.CLOSED);
    }
    
    @Override
    public List<Ticket> getUnassignedTickets() {
        return ticketRepository.findByAssignedToIsNullAndStatusNot(TicketStatus.CLOSED);
    }
    
    @Override
    public void closeExpiredTickets() {
        // Close tickets that have been resolved for more than 30 days
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        List<Ticket> resolvedTickets = ticketRepository.findByStatusAndResolvedAtBefore(TicketStatus.RESOLVED, thirtyDaysAgo);
        
        for (Ticket ticket : resolvedTickets) {
            ticket.setStatus(TicketStatus.CLOSED);
            ticket.setClosedAt(LocalDateTime.now());
        }
        
        if (!resolvedTickets.isEmpty()) {
            ticketRepository.saveAll(resolvedTickets);
        }
    }

    // Helper methods
    private Ticket getTicketById(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Ticket not found: " + id));
    }
    
    private void setSLADeadline(Ticket ticket, TicketPriority priority) {
        LocalDateTime deadline = LocalDateTime.now();
        
        // Set SLA deadline based on priority:
        // LOW: 5 days
        // MEDIUM: 3 days
        // HIGH: 24 hours
        // URGENT: 2 hours
        switch (priority) {
            case LOW:
                deadline = deadline.plusDays(5);
                break;
            case MEDIUM:
                deadline = deadline.plusDays(3);
                break;
            case HIGH:
                deadline = deadline.plusHours(24);
                break;
            case URGENT:
                deadline = deadline.plusHours(2);
                break;
            default:
                deadline = deadline.plusDays(3);
        }
        
        ticket.setSlaDeadline(deadline);
    }
    
    /**
     * Generate a unique ticket number in format: TKT-YYYYMMDD-HHMMSS-XXX
     * Uses timestamp + random to ensure uniqueness
     */
    private String generateTicketNumber() {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        String datePrefix = now.format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));
        String timePrefix = now.format(java.time.format.DateTimeFormatter.ofPattern("HHmmss"));
        
        // Add random 3-digit suffix to ensure uniqueness
        int randomSuffix = (int)(Math.random() * 1000);
        
        return String.format("TKT-%s-%s-%03d", datePrefix, timePrefix, randomSuffix);
    }
}