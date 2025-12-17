package com.offket.crm.controller;

import com.offket.crm.model.User;
import com.offket.crm.repository.UserRepository;
import com.offket.crm.service.SubscriptionService;
import com.offket.crm.service.PaymentService;
import com.offket.crm.service.PhonePeService;
import com.offket.crm.service.SecurityService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/subscription")
@CrossOrigin(origins = {"${frontend.url:http://localhost:3000}", "http://localhost:3000", "http://localhost:5173", "http://127.0.0.1:3000", "http://127.0.0.1:5173"}, allowCredentials = "true")
public class SubscriptionController {
    
    private final SubscriptionService subscriptionService;
    private final PaymentService paymentService;
    private final PhonePeService phonePeService;
    private final SecurityService securityService;
    private final UserRepository userRepository;
    
    private static final double SUBSCRIPTION_AMOUNT = 500.0; // Monthly subscription amount (1/4 of Zoho CRM pricing: 2000 INR/month)
    
    public SubscriptionController(SubscriptionService subscriptionService,
                                 PaymentService paymentService,
                                 PhonePeService phonePeService,
                                 SecurityService securityService,
                                 UserRepository userRepository) {
        this.subscriptionService = subscriptionService;
        this.paymentService = paymentService;
        this.phonePeService = phonePeService;
        this.securityService = securityService;
        this.userRepository = userRepository;
    }
    
    /**
     * Get current user's subscription status
     */
    @GetMapping("/status")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPER_ADMIN')")
    public ResponseEntity<Map<String, Object>> getSubscriptionStatus() {
        User currentUser = securityService.getCurrentUser();
        
        Map<String, Object> response = new HashMap<>();
        response.put("hasValidSubscription", subscriptionService.hasValidSubscription(currentUser));
        response.put("statusMessage", subscriptionService.getSubscriptionStatusMessage(currentUser));
        response.put("subscriptionStatus", currentUser.getSubscriptionStatus());
        response.put("trialStartDate", currentUser.getTrialStartDate());
        response.put("subscriptionEndDate", currentUser.getSubscriptionEndDate());
        response.put("isInTrial", subscriptionService.isInTrial(currentUser));
        response.put("isExpired", subscriptionService.isSubscriptionExpired(currentUser));
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Activate subscription after payment (for admins)
     * This endpoint would typically be called after successful payment processing
     */
    @PostMapping("/activate")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Map<String, Object>> activateSubscription() {
        User currentUser = securityService.getCurrentUser();
        
        // Only admins can activate subscription
        if (currentUser.getRoles() == null || currentUser.getRoles().stream()
                .noneMatch(role -> "ADMIN".equals(role.getName()))) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Only admin users can activate subscription");
            return ResponseEntity.badRequest().body(error);
        }
        
        subscriptionService.activateSubscription(currentUser);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Subscription activated successfully");
        response.put("subscriptionEndDate", currentUser.getSubscriptionEndDate());
        response.put("subscriptionStatus", currentUser.getSubscriptionStatus());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Super admin can activate subscription for any admin
     */
    @PostMapping("/activate/{adminId}")
    @PreAuthorize("hasAuthority('ROLE_SUPER_ADMIN')")
    public ResponseEntity<Map<String, Object>> activateSubscriptionForAdmin(@PathVariable Long adminId) {
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Admin not found"));
        
        // Verify it's an admin
        if (admin.getRoles() == null || admin.getRoles().stream()
                .noneMatch(role -> "ADMIN".equals(role.getName()))) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "User is not an admin");
            return ResponseEntity.badRequest().body(error);
        }
        
        subscriptionService.activateSubscription(admin);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Subscription activated successfully for admin: " + admin.getUsername());
        response.put("subscriptionEndDate", admin.getSubscriptionEndDate());
        response.put("subscriptionStatus", admin.getSubscriptionStatus());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get subscription amount and payment details
     */
    @GetMapping("/payment-details")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Map<String, Object>> getPaymentDetails() {
        Map<String, Object> response = new HashMap<>();
        response.put("amount", SUBSCRIPTION_AMOUNT);
        response.put("currency", "INR");
        response.put("duration", "30 days");
        response.put("description", "Monthly subscription for CRM access");
        response.put("pricingNote", "75% discount compared to Zoho CRM pricing (₹2000/month)");
        response.put("comparison", "Zoho CRM: ₹2000/month | Our CRM: ₹500/month (1/4 of Zoho price)");
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Generate PhonePe payment request
     * Returns payment details and QR code information
     */
    @PostMapping("/generate-payment")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Map<String, Object>> generatePayment(@RequestBody Map<String, Object> request) {
        User currentUser = securityService.getCurrentUser();
        
        // Only admins can generate payments
        if (currentUser.getRoles() == null || currentUser.getRoles().stream()
                .noneMatch(role -> "ADMIN".equals(role.getName()))) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Only admin users can generate payments");
            return ResponseEntity.badRequest().body(error);
        }
        
        // Extract amount
        Double amount = request.get("amount") != null ? 
            Double.parseDouble(request.get("amount").toString()) : SUBSCRIPTION_AMOUNT;
        
        // Generate payment request
        Map<String, Object> paymentRequest = phonePeService.generatePaymentRequest(
            currentUser.getId(), 
            amount
        );
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Payment request generated. Please scan the PhonePe QR code to pay.");
        response.put("merchantTransactionId", paymentRequest.get("merchantTransactionId"));
        response.put("amount", amount);
        response.put("currency", "INR");
        response.put("merchantName", "Chundi Chandra Mohan");
        response.put("instructions", "Scan the PhonePe QR code using PhonePe app. Subscription will be activated automatically after payment confirmation.");
        response.put("qrCodeAvailable", true);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Process payment with scanner
     * This endpoint receives scanner data and processes the payment
     */
    @PostMapping("/pay")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Map<String, Object>> processPayment(@RequestBody Map<String, Object> paymentRequest) {
        User currentUser = securityService.getCurrentUser();
        
        // Only admins can make payments
        if (currentUser.getRoles() == null || currentUser.getRoles().stream()
                .noneMatch(role -> "ADMIN".equals(role.getName()))) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Only admin users can process payments");
            return ResponseEntity.badRequest().body(error);
        }
        
        // Extract payment data
        Double amount = paymentRequest.get("amount") != null ? 
            Double.parseDouble(paymentRequest.get("amount").toString()) : SUBSCRIPTION_AMOUNT;
        String paymentMethod = paymentRequest.get("paymentMethod") != null ? 
            paymentRequest.get("paymentMethod").toString() : "PHONEPE";
        
        @SuppressWarnings("unchecked")
        Map<String, String> paymentData = (Map<String, String>) paymentRequest.get("paymentData");
        
        // Process payment
        PaymentService.PaymentResult result = paymentService.processPayment(
            currentUser.getId(), 
            amount, 
            paymentMethod, 
            paymentData
        );
        
        Map<String, Object> response = new HashMap<>();
        if (result.isSuccess()) {
            response.put("success", true);
            response.put("message", result.getMessage());
            response.put("transactionId", result.getTransactionId());
            response.put("details", result.getDetails());
            
            // Reload user to get updated subscription
            User updatedUser = userRepository.findById(currentUser.getId()).orElse(currentUser);
            response.put("subscriptionStatus", updatedUser.getSubscriptionStatus());
            response.put("subscriptionEndDate", updatedUser.getSubscriptionEndDate());
            
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("error", result.getMessage());
            response.put("transactionId", result.getTransactionId());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Verify payment status
     */
    @GetMapping("/payment/verify/{transactionId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Map<String, Object>> verifyPayment(@PathVariable String transactionId) {
        boolean verified = paymentService.verifyPayment(transactionId);
        PaymentService.PaymentStatus status = paymentService.getPaymentStatus(transactionId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("verified", verified);
        response.put("status", status != null ? status.toString() : "UNKNOWN");
        response.put("transactionId", transactionId);
        
        return ResponseEntity.ok(response);
    }
}

