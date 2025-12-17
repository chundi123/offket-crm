package com.offket.crm.service;

import com.offket.crm.model.User;
import java.time.LocalDateTime;

public interface SubscriptionService {
    /**
     * Check if user has valid subscription (trial or paid)
     * @param user The user to check
     * @return true if user can access the application, false otherwise
     */
    boolean hasValidSubscription(User user);
    
    /**
     * Get subscription status message
     * @param user The user to check
     * @return Status message
     */
    String getSubscriptionStatusMessage(User user);
    
    /**
     * Start trial for admin user (1 hour free trial)
     * @param user The admin user
     */
    void startTrial(User user);
    
    /**
     * Activate subscription after payment (1 month)
     * @param user The admin user
     */
    void activateSubscription(User user);
    
    /**
     * Check if user is in trial period
     * @param user The user to check
     * @return true if in trial, false otherwise
     */
    boolean isInTrial(User user);
    
    /**
     * Check if subscription is expired
     * @param user The user to check
     * @return true if expired, false otherwise
     */
    boolean isSubscriptionExpired(User user);
}

