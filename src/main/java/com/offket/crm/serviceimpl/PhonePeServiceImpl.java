package com.offket.crm.serviceimpl;

import com.offket.crm.model.User;
import com.offket.crm.repository.UserRepository;
import com.offket.crm.service.PhonePeService;
import com.offket.crm.service.SubscriptionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * PhonePe Payment Service Implementation
 * Integrates with PhonePe payment gateway for subscription payments
 */
@Service
public class PhonePeServiceImpl implements PhonePeService {
    
    private static final Logger logger = LoggerFactory.getLogger(PhonePeServiceImpl.class);
    
    // PhonePe API Configuration (set these in application.yml)
    @Value("${phonepe.merchant.id:}")
    private String merchantId;
    
    @Value("${phonepe.salt.key:}")
    private String saltKey;
    
    @Value("${phonepe.api.url:https://api.phonepe.com}")
    private String phonepeApiUrl;
    
    @Value("${phonepe.webhook.url:}")
    private String webhookUrl;
    
    private final UserRepository userRepository;
    private final SubscriptionService subscriptionService;
    
    // In-memory storage for pending payments (replace with database in production)
    private final Map<String, PendingPayment> pendingPayments = new HashMap<>();
    
    public PhonePeServiceImpl(UserRepository userRepository, 
                             SubscriptionService subscriptionService) {
        this.userRepository = userRepository;
        this.subscriptionService = subscriptionService;
    }
    
    @Override
    public boolean verifyPayment(String transactionId, Double amount) {
        try {
            PendingPayment payment = pendingPayments.get(transactionId);
            if (payment == null) {
                logger.warn("Payment not found for transaction: {}", transactionId);
                return false;
            }
            
            // Payment verification is handled via webhook
            // Return true if payment exists and amount matches
            return payment.getAmount().equals(amount) && payment.isVerified();
            
        } catch (Exception e) {
            logger.error("Error verifying PhonePe payment: {}", e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    @Transactional
    public PaymentVerificationResult processWebhook(Map<String, Object> webhookData) {
        try {
            logger.info("Received PhonePe webhook: {}", webhookData);
            
            // Extract webhook data (adjust based on PhonePe's actual webhook format)
            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) webhookData.get("data");
            if (data == null) {
                return new PaymentVerificationResult(false, null, "Invalid webhook data");
            }
            
            String phonepeTransactionId = (String) data.get("transactionId");
            String merchantTransactionId = (String) data.get("merchantTransactionId");
            String code = (String) data.get("code");
            Double amount = data.get("amount") != null ? 
                Double.parseDouble(data.get("amount").toString()) : null;
            
            // Verify webhook signature (important for security)
            // Note: Implement PhonePe webhook signature verification in production
            
            if (!"PAYMENT_SUCCESS".equals(code)) {
                logger.warn("Payment failed or pending. Code: {}", code);
                return new PaymentVerificationResult(false, merchantTransactionId, 
                    "Payment not successful. Status: " + code);
            }
            
            // Find pending payment
            PendingPayment payment = pendingPayments.get(merchantTransactionId);
            if (payment == null) {
                logger.warn("Pending payment not found for transaction: {}", merchantTransactionId);
                return new PaymentVerificationResult(false, merchantTransactionId, 
                    "Payment transaction not found");
            }
            
            // Verify amount matches
            if (amount != null && !payment.getAmount().equals(amount)) {
                logger.warn("Amount mismatch. Expected: {}, Received: {}", payment.getAmount(), amount);
                return new PaymentVerificationResult(false, merchantTransactionId, 
                    "Payment amount mismatch");
            }
            
            // Mark payment as verified
            payment.setVerified(true);
            payment.setPhonepeTransactionId(phonepeTransactionId);
            
            // Activate subscription for the user
            User user = userRepository.findById(payment.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            subscriptionService.activateSubscription(user);
            
            PaymentVerificationResult result = new PaymentVerificationResult(
                true, merchantTransactionId, "Payment verified and subscription activated");
            result.setPhonepeTransactionId(phonepeTransactionId);
            result.setAmount(amount);
            
            logger.info("Payment verified successfully. Transaction: {}, User: {}", 
                merchantTransactionId, user.getEmail());
            
            return result;
            
        } catch (Exception e) {
            logger.error("Error processing PhonePe webhook: {}", e.getMessage(), e);
            return new PaymentVerificationResult(false, null, 
                "Error processing webhook: " + e.getMessage());
        }
    }
    
    @Override
    public Map<String, Object> generatePaymentRequest(Long userId, Double amount) {
        // Generate unique merchant transaction ID
        String merchantTransactionId = "TXN-" + System.currentTimeMillis() + "-" + 
            UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        
        // Store pending payment
        PendingPayment payment = new PendingPayment();
        payment.setUserId(userId);
        payment.setAmount(amount);
        payment.setMerchantTransactionId(merchantTransactionId);
        payment.setVerified(false);
        payment.setCreatedAt(System.currentTimeMillis());
        
        pendingPayments.put(merchantTransactionId, payment);
        
        // Return payment request data
        Map<String, Object> response = new HashMap<>();
        response.put("merchantTransactionId", merchantTransactionId);
        response.put("amount", amount);
        response.put("currency", "INR");
        response.put("qrCodeInfo", "Scan the PhonePe QR code to pay");
        response.put("merchantName", "Chundi Chandra Mohan");
        response.put("message", "Scan the QR code using PhonePe app to complete payment");
        
        return response;
    }
    
    /**
     * Pending payment data structure
     */
    private static class PendingPayment {
        private Long userId;
        private Double amount;
        private String merchantTransactionId;
        private String phonepeTransactionId;
        private boolean verified;
        private long createdAt;
        
        // Getters and setters
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public Double getAmount() { return amount; }
        public void setAmount(Double amount) { this.amount = amount; }
        public String getMerchantTransactionId() { return merchantTransactionId; }
        public void setMerchantTransactionId(String merchantTransactionId) { this.merchantTransactionId = merchantTransactionId; }
        public String getPhonepeTransactionId() { return phonepeTransactionId; }
        public void setPhonepeTransactionId(String phonepeTransactionId) { this.phonepeTransactionId = phonepeTransactionId; }
        public boolean isVerified() { return verified; }
        public void setVerified(boolean verified) { this.verified = verified; }
        public long getCreatedAt() { return createdAt; }
        public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    }
}

