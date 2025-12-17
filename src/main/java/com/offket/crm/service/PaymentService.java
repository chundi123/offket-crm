package com.offket.crm.service;

import java.util.Map;

public interface PaymentService {
    /**
     * Process payment for subscription
     * @param userId The user ID requesting subscription
     * @param amount The payment amount
     * @param paymentMethod Payment method (e.g., "SCANNER", "CARD", "UPI")
     * @param paymentData Additional payment data (transaction ID, scanner data, etc.)
     * @return Payment result with transaction details
     */
    PaymentResult processPayment(Long userId, Double amount, String paymentMethod, Map<String, String> paymentData);
    
    /**
     * Verify payment transaction
     * @param transactionId The transaction ID to verify
     * @return true if payment is verified, false otherwise
     */
    boolean verifyPayment(String transactionId);
    
    /**
     * Get payment status
     * @param transactionId The transaction ID
     * @return Payment status
     */
    PaymentStatus getPaymentStatus(String transactionId);
    
    /**
     * Payment result DTO
     */
    class PaymentResult {
        private boolean success;
        private String transactionId;
        private String message;
        private Map<String, Object> details;
        
        public PaymentResult(boolean success, String transactionId, String message) {
            this.success = success;
            this.transactionId = transactionId;
            this.message = message;
        }
        
        public PaymentResult(boolean success, String transactionId, String message, Map<String, Object> details) {
            this.success = success;
            this.transactionId = transactionId;
            this.message = message;
            this.details = details;
        }
        
        // Getters and setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getTransactionId() { return transactionId; }
        public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public Map<String, Object> getDetails() { return details; }
        public void setDetails(Map<String, Object> details) { this.details = details; }
    }
    
    /**
     * Payment status enum
     */
    enum PaymentStatus {
        PENDING, SUCCESS, FAILED, REFUNDED
    }
}

