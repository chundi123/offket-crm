package com.offket.crm.service;

import java.util.Map;

/**
 * PhonePe Payment Service Interface
 * Handles PhonePe payment verification and webhook processing
 */
public interface PhonePeService {
    /**
     * Verify PhonePe payment transaction
     * @param transactionId PhonePe transaction ID
     * @param amount Payment amount
     * @return true if payment is verified, false otherwise
     */
    boolean verifyPayment(String transactionId, Double amount);
    
    /**
     * Process PhonePe webhook notification
     * @param webhookData Webhook payload from PhonePe
     * @return Payment verification result
     */
    PaymentVerificationResult processWebhook(Map<String, Object> webhookData);
    
    /**
     * Generate payment request for PhonePe
     * @param userId User ID
     * @param amount Payment amount
     * @return Payment request data including QR code info
     */
    Map<String, Object> generatePaymentRequest(Long userId, Double amount);
    
    /**
     * Payment verification result
     */
    class PaymentVerificationResult {
        private boolean success;
        private String transactionId;
        private String phonepeTransactionId;
        private Double amount;
        private String message;
        
        public PaymentVerificationResult(boolean success, String transactionId, String message) {
            this.success = success;
            this.transactionId = transactionId;
            this.message = message;
        }
        
        // Getters and setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getTransactionId() { return transactionId; }
        public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
        public String getPhonepeTransactionId() { return phonepeTransactionId; }
        public void setPhonepeTransactionId(String phonepeTransactionId) { this.phonepeTransactionId = phonepeTransactionId; }
        public Double getAmount() { return amount; }
        public void setAmount(Double amount) { this.amount = amount; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
}

