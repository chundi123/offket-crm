package com.offket.crm.serviceimpl;

import com.offket.crm.model.User;
import com.offket.crm.repository.UserRepository;
import com.offket.crm.service.PaymentService;
import com.offket.crm.service.PhonePeService;
import com.offket.crm.service.SubscriptionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Payment Service Implementation
 * Handles payment processing with PhonePe integration
 */
@Service
public class PaymentServiceImpl implements PaymentService {
    
    private static final double SUBSCRIPTION_AMOUNT = 500.0; // Monthly subscription amount (1/4 of Zoho CRM pricing: 2000 INR/month)
    
    private final UserRepository userRepository;
    private final SubscriptionService subscriptionService;
    private final PhonePeService phonePeService;
    
    // In-memory storage for transactions (replace with database in production)
    private final Map<String, PaymentStatus> transactionStore = new HashMap<>();
    
    public PaymentServiceImpl(UserRepository userRepository, 
                             SubscriptionService subscriptionService,
                             PhonePeService phonePeService) {
        this.userRepository = userRepository;
        this.subscriptionService = subscriptionService;
        this.phonePeService = phonePeService;
    }
    
    @Override
    @Transactional
    public PaymentResult processPayment(Long userId, Double amount, String paymentMethod, Map<String, String> paymentData) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            // Validate amount
            if (amount == null || amount < SUBSCRIPTION_AMOUNT) {
                return new PaymentResult(false, null, 
                    String.format("Payment amount must be at least %.2f", SUBSCRIPTION_AMOUNT));
            }
            
            // Generate transaction ID
            String transactionId = generateTransactionId();
            
            // Generate payment request for PhonePe
            if ("SCANNER".equalsIgnoreCase(paymentMethod) || "PHONEPE".equalsIgnoreCase(paymentMethod)) {
                // Generate payment request (returns merchant transaction ID)
                Map<String, Object> paymentRequest = phonePeService.generatePaymentRequest(userId, amount);
                String merchantTransactionId = (String) paymentRequest.get("merchantTransactionId");
                
                // Store transaction as PENDING (will be verified via webhook)
                transactionStore.put(merchantTransactionId, PaymentStatus.PENDING);
                
                Map<String, Object> details = new HashMap<>();
                details.put("userId", userId);
                details.put("amount", amount);
                details.put("paymentMethod", paymentMethod);
                details.put("merchantTransactionId", merchantTransactionId);
                details.put("qrCodeInfo", paymentRequest.get("qrCodeInfo"));
                details.put("message", "Please scan the PhonePe QR code to complete payment. Subscription will be activated automatically after payment confirmation.");
                
                return new PaymentResult(true, merchantTransactionId, 
                    "Payment request generated. Please scan QR code to pay.", details);
            }
            
            // For other payment methods
            boolean paymentSuccess = processPaymentWithScanner(paymentMethod, paymentData);
            
            if (paymentSuccess) {
                // Activate subscription
                subscriptionService.activateSubscription(user);
                
                // Store transaction
                transactionStore.put(transactionId, PaymentStatus.SUCCESS);
                
                Map<String, Object> details = new HashMap<>();
                details.put("userId", userId);
                details.put("amount", amount);
                details.put("paymentMethod", paymentMethod);
                details.put("subscriptionEndDate", user.getSubscriptionEndDate());
                
                return new PaymentResult(true, transactionId, "Payment successful. Subscription activated.", details);
            } else {
                transactionStore.put(transactionId, PaymentStatus.FAILED);
                return new PaymentResult(false, transactionId, "Payment processing failed. Please try again.");
            }
            
        } catch (Exception e) {
            return new PaymentResult(false, null, "Payment processing error: " + e.getMessage());
        }
    }
    
    /**
     * Process payment with PhonePe scanner
     */
    private boolean processPaymentWithScanner(String paymentMethod, Map<String, String> paymentData) {
        if ("SCANNER".equalsIgnoreCase(paymentMethod) || "PHONEPE".equalsIgnoreCase(paymentMethod)) {
            // Extract PhonePe transaction ID from payment data
            String phonepeTransactionId = paymentData != null ? paymentData.get("phonepeTransactionId") : null;
            String merchantTransactionId = paymentData != null ? paymentData.get("merchantTransactionId") : null;
            
            if (phonepeTransactionId != null && merchantTransactionId != null) {
                // Verify payment with PhonePe
                // Note: In production, you should verify the payment amount as well
                return phonePeService.verifyPayment(merchantTransactionId, null);
            }
            
            // If no transaction ID provided, assume payment will be verified via webhook
            // Return true to allow payment request generation
            return true;
        }
        
        // For other payment methods (CARD, UPI, etc.)
        return false;
    }
    
    @Override
    public boolean verifyPayment(String transactionId) {
        PaymentStatus status = transactionStore.get(transactionId);
        return status != null && status == PaymentStatus.SUCCESS;
    }
    
    @Override
    public PaymentStatus getPaymentStatus(String transactionId) {
        return transactionStore.getOrDefault(transactionId, PaymentStatus.PENDING);
    }
    
    private String generateTransactionId() {
        return "TXN-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}

