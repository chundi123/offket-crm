package com.offket.crm.serviceimpl;

import com.offket.crm.model.User;
import com.offket.crm.repository.UserRepository;
import com.offket.crm.service.SubscriptionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
public class SubscriptionServiceImpl implements SubscriptionService {
    
    private static final long TRIAL_DURATION_HOURS = 1; // 1 hour free trial
    private static final long SUBSCRIPTION_DURATION_DAYS = 30; // 1 month subscription
    
    private final UserRepository userRepository;
    
    public SubscriptionServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    
    @Override
    public boolean hasValidSubscription(User user) {
        // SUPER_ADMIN always has access
        if (user.getRoles() != null && user.getRoles().stream()
                .anyMatch(role -> "SUPER_ADMIN".equals(role.getName()))) {
            return true;
        }
        
        // SALES and SUPPORT users inherit access from their admin
        // They don't need subscription check
        if (user.getRoles() != null && user.getRoles().stream()
                .anyMatch(role -> "SALES".equals(role.getName()) || 
                                 "SALE".equals(role.getName()) || 
                                 "SUPPORT".equals(role.getName()))) {
            return true;
        }
        
        // Only ADMIN users need subscription
        if (user.getRoles() == null || user.getRoles().stream()
                .noneMatch(role -> "ADMIN".equals(role.getName()))) {
            return true; // Non-admin users don't need subscription
        }
        
        // Check if paused by super admin
        if (user.getPaused() != null && user.getPaused()) {
            return false;
        }
        
        // Check subscription status
        String status = user.getSubscriptionStatus();
        if (status == null || status.isEmpty()) {
            // No status set - start trial
            startTrial(user);
            return true;
        }
        
        if ("TRIAL".equals(status)) {
            return isInTrial(user);
        }
        
        if ("ACTIVE".equals(status)) {
            return !isSubscriptionExpired(user);
        }
        
        // EXPIRED or CANCELLED
        return false;
    }
    
    @Override
    public String getSubscriptionStatusMessage(User user) {
        // SUPER_ADMIN, SALES, SUPPORT don't need subscription
        if (user.getRoles() != null && user.getRoles().stream()
                .anyMatch(role -> "SUPER_ADMIN".equals(role.getName()) || 
                                 "SALES".equals(role.getName()) || 
                                 "SALE".equals(role.getName()) || 
                                 "SUPPORT".equals(role.getName()))) {
            return null;
        }
        
        // Only ADMIN users need subscription
        if (user.getRoles() == null || user.getRoles().stream()
                .noneMatch(role -> "ADMIN".equals(role.getName()))) {
            return null;
        }
        
        if (user.getPaused() != null && user.getPaused()) {
            return "Your account has been paused. Please contact support.";
        }
        
        String status = user.getSubscriptionStatus();
        if (status == null || status.isEmpty()) {
            return "Starting your free trial...";
        }
        
        if ("TRIAL".equals(status)) {
            if (isInTrial(user)) {
                LocalDateTime trialEnd = user.getTrialStartDate().plusHours(TRIAL_DURATION_HOURS);
                long minutesLeft = ChronoUnit.MINUTES.between(LocalDateTime.now(), trialEnd);
                if (minutesLeft > 0) {
                    return String.format("Free trial active. %d minutes remaining.", minutesLeft);
                }
            }
            return "Your free trial has expired. Please subscribe to continue using the application.";
        }
        
        if ("ACTIVE".equals(status)) {
            if (isSubscriptionExpired(user)) {
                return "Your subscription has expired. Please renew to continue using the application.";
            }
            LocalDateTime endDate = user.getSubscriptionEndDate();
            if (endDate != null) {
                long daysLeft = ChronoUnit.DAYS.between(LocalDateTime.now(), endDate);
                if (daysLeft > 0) {
                    return String.format("Subscription active. %d days remaining.", daysLeft);
                }
            }
            return "Your subscription has expired. Please renew to continue using the application.";
        }
        
        if ("EXPIRED".equals(status)) {
            return "Your subscription has expired. Please renew to continue using the application.";
        }
        
        if ("CANCELLED".equals(status)) {
            return "Your subscription has been cancelled. Please contact support.";
        }
        
        return "Subscription status unknown. Please contact support.";
    }
    
    @Override
    @Transactional
    public void startTrial(User user) {
        if (user.getTrialStartDate() == null) {
            user.setTrialStartDate(LocalDateTime.now());
            user.setSubscriptionStatus("TRIAL");
            userRepository.save(user);
        }
    }
    
    @Override
    @Transactional
    public void activateSubscription(User user) {
        LocalDateTime now = LocalDateTime.now();
        user.setSubscriptionEndDate(now.plusDays(SUBSCRIPTION_DURATION_DAYS));
        user.setSubscriptionStatus("ACTIVE");
        user.setPaused(false);
        userRepository.save(user);
    }
    
    @Override
    public boolean isInTrial(User user) {
        if (user.getTrialStartDate() == null || !"TRIAL".equals(user.getSubscriptionStatus())) {
            return false;
        }
        
        LocalDateTime trialEnd = user.getTrialStartDate().plusHours(TRIAL_DURATION_HOURS);
        return LocalDateTime.now().isBefore(trialEnd);
    }
    
    @Override
    public boolean isSubscriptionExpired(User user) {
        if (user.getSubscriptionEndDate() == null) {
            return true;
        }
        
        return LocalDateTime.now().isAfter(user.getSubscriptionEndDate());
    }
}

