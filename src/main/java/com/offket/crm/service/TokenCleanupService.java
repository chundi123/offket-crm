package com.offket.crm.service;

import com.offket.crm.repository.TokenBlacklistRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class TokenCleanupService {
    
    @Autowired
    private TokenBlacklistRepository tokenBlacklistRepository;
    
    /**
     * Clean up expired tokens every hour
     */
    @Scheduled(fixedRate = 3600000) // Run every hour
    @Transactional
    public void cleanUpExpiredTokens() {
        tokenBlacklistRepository.deleteByExpiryDateBefore(Instant.now());
    }
}