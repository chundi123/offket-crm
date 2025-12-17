package com.offket.crm.filter;

import com.offket.crm.model.User;
import com.offket.crm.repository.UserRepository;
import com.offket.crm.service.SubscriptionService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filter to check subscription status on each API request
 * Blocks access if subscription is expired
 */
@Component
public class SubscriptionFilter extends OncePerRequestFilter {
    
    private final SubscriptionService subscriptionService;
    private final UserRepository userRepository;
    
    public SubscriptionFilter(SubscriptionService subscriptionService, UserRepository userRepository) {
        this.subscriptionService = subscriptionService;
        this.userRepository = userRepository;
    }
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                   FilterChain filterChain) throws ServletException, IOException {
        
        // Skip subscription check for public endpoints
        String path = request.getRequestURI();
        if (path.startsWith("/api/auth") || 
            path.startsWith("/api/subscription") || // Allow subscription endpoints
            path.startsWith("/api/webhooks") || // Allow webhook endpoints
            path.startsWith("/v3/api-docs") ||
            path.startsWith("/swagger") ||
            path.startsWith("/actuator") ||
            "OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }
        
        // Check subscription for authenticated users
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() && 
            !"anonymousUser".equals(authentication.getName())) {
            
            try {
                User user = userRepository.findByEmail(authentication.getName())
                        .orElse(null);
                
                if (user != null && !subscriptionService.hasValidSubscription(user)) {
                    String message = subscriptionService.getSubscriptionStatusMessage(user);
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType("application/json");
                    response.getWriter().write(
                        String.format("{\"error\":\"Subscription expired\",\"message\":\"%s\"}", 
                        message != null ? message : "Your subscription has expired. Please renew to continue.")
                    );
                    return;
                }
            } catch (Exception e) {
                // Log error but don't block request
                logger.error("Error checking subscription: " + e.getMessage(), e);
            }
        }
        
        filterChain.doFilter(request, response);
    }
}

