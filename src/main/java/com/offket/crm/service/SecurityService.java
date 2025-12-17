package com.offket.crm.service;

import com.offket.crm.model.User;

public interface SecurityService {
    
    /**
     * Get the currently authenticated user
     */
    User getCurrentUser();
    
    /**
     * Check if the current user has admin role
     */
    boolean isAdmin();
    
    /**
     * Check if the current user has super admin role
     */
    boolean isSuperAdmin();
    
    /**
     * Check if the current user has sales role
     */
    boolean isSales();
    
    /**
     * Check if the current user has support role
     */
    boolean isSupport();
    
    /**
     * Check if user has admin role
     */
    boolean isAdmin(User user);
    
    /**
     * Check if user has sales role
     */
    boolean isSales(User user);
    
    /**
     * Check if user has support role
     */
    boolean isSupport(User user);
    
    /**
     * Check if the current user is the owner of a lead
     */
    boolean isLeadOwner(Long leadId);
    
    /**
     * Check if the current user is the owner of a deal
     */
    boolean isDealOwner(Long dealId);
    
    /**
     * Check if the current user is assigned to a task
     */
    boolean isTaskAssignee(Long taskId);
    
    /**
     * Check if the current user is assigned to a ticket
     */
    boolean isTicketAssignee(Long ticketId);
    
    /**
     * Validate that the current user can access a lead
     * Throws AccessDeniedException if access is denied
     */
    void validateLeadAccess(Long leadId);
    
    /**
     * Validate that the current user can access a deal
     * Throws AccessDeniedException if access is denied
     */
    void validateDealAccess(Long dealId);
    
    /**
     * Validate that the current user can access a task
     * Throws AccessDeniedException if access is denied
     */
    void validateTaskAccess(Long taskId);
    
    /**
     * Validate that the current user can access a ticket
     * Throws AccessDeniedException if access is denied
     */
    void validateTicketAccess(Long ticketId);
    
    /**
     * Check if a lead is convertible by the current user
     */
    boolean canConvertLead(Long leadId);
    
    /**
     * Get the admin ID for the current user's context
     * - For ADMIN users: returns their own ID
     * - For SALES/SUPPORT users: returns their parent_admin_id
     * - For SUPER_ADMIN: returns null (can access all)
     */
    Long getAdminContextId();
    
    /**
     * Get the admin ID for a given user
     * - For ADMIN users: returns their own ID
     * - For SALES/SUPPORT users: returns their parent_admin_id
     */
    Long getAdminContextId(User user);
    
    /**
     * Check if current user can access data belonging to a specific admin context
     */
    boolean canAccessAdminContext(Long adminId);
    
    /**
     * Get all user IDs that belong to the current admin context
     * Returns list of user IDs including the admin and all their sales/support users
     */
    java.util.List<Long> getAdminContextUserIds();
}