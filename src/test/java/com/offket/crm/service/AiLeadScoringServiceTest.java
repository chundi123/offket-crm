package com.offket.crm.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.crm.dto.lead.AiLeadScoreDto;
import com.offket.crm.model.Lead;
import com.offket.crm.model.LeadSource;
import com.offket.crm.model.LeadStatus;
import com.offket.crm.model.User;
import com.offket.crm.repository.AiLeadScoreRepository;
import com.offket.crm.serviceimpl.AiLeadScoringServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class AiLeadScoringServiceTest {

    @Mock
    private AiLeadScoreRepository aiLeadScoreRepository;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private AiLeadScoringServiceImpl aiLeadScoringService;

    private Lead testLead;
    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");

        testLead = new Lead();
        testLead.setId(1L);
        testLead.setTitle("Test Lead");
        testLead.setSource(LeadSource.REFERRAL);
        testLead.setStatus(LeadStatus.NEW);
        testLead.setAmountEstimate(new BigDecimal("50000"));
        testLead.setAssignedTo(testUser);
        testLead.setCreatedAt(LocalDateTime.now().minusDays(5));
    }

    @Test
    void scoreLead_ReturnsValidScore() {
        // When
        AiLeadScoreDto scoreDto = aiLeadScoringService.scoreLead(testLead);

        // Then
        assertNotNull(scoreDto);
        assertEquals(testLead.getId(), scoreDto.getLeadId());
        assertNotNull(scoreDto.getScore());
        assertNotNull(scoreDto.getConfidence());
        assertNotNull(scoreDto.getModelVersion());
        assertTrue(scoreDto.getScore().compareTo(BigDecimal.ZERO) >= 0);
        assertTrue(scoreDto.getScore().compareTo(BigDecimal.valueOf(100)) <= 0);
        assertTrue(scoreDto.getConfidence().compareTo(BigDecimal.ZERO) >= 0);
        assertTrue(scoreDto.getConfidence().compareTo(BigDecimal.valueOf(100)) <= 0);
    }

    @Test
    void scoreLead_HighValueReferralLead_ReturnsHighScore() {
        // Given
        testLead.setSource(LeadSource.REFERRAL);
        testLead.setStatus(LeadStatus.NEGOTIATION);
        testLead.setAmountEstimate(new BigDecimal("100000"));
        testLead.setAssignedTo(testUser);
        testLead.setCreatedAt(LocalDateTime.now().minusDays(1));

        // When
        AiLeadScoreDto scoreDto = aiLeadScoringService.scoreLead(testLead);

        // Then
        assertNotNull(scoreDto);
        // High-value, recent, referral lead in negotiation should have high score
        assertTrue(scoreDto.getScore().compareTo(BigDecimal.valueOf(80)) > 0);
    }

    @Test
    void scoreLead_LowValueOldUnassignedLead_ReturnsLowScore() {
        // Given
        testLead.setSource(LeadSource.WEBSITE);
        testLead.setStatus(LeadStatus.NEW);
        testLead.setAmountEstimate(new BigDecimal("1000"));
        testLead.setAssignedTo(null);
        testLead.setCreatedAt(LocalDateTime.now().minusDays(100));

        // When
        AiLeadScoreDto scoreDto = aiLeadScoringService.scoreLead(testLead);

        // Then
        assertNotNull(scoreDto);
        // Low-value, old, unassigned, website lead should have low score
        assertTrue(scoreDto.getScore().compareTo(BigDecimal.valueOf(30)) < 0);
    }

    @Test
    void scoreLead_ConfidenceBasedOnAvailableFactors() {
        // Given lead with all factors
        testLead.setSource(LeadSource.REFERRAL);
        testLead.setStatus(LeadStatus.QUALIFIED);
        testLead.setAmountEstimate(new BigDecimal("50000"));
        testLead.setAssignedTo(testUser);
        testLead.setCreatedAt(LocalDateTime.now().minusDays(5));

        // When
        AiLeadScoreDto scoreDto = aiLeadScoringService.scoreLead(testLead);

        // Then
        assertNotNull(scoreDto);
        // With all 5 factors available, confidence should be 100%
        assertEquals(BigDecimal.valueOf(100.00).setScale(2), scoreDto.getConfidence());
    }

    @Test
    void scoreLead_MinimumConfidenceWhenNoFactors() {
        // Given lead with no factors
        Lead emptyLead = new Lead();
        emptyLead.setId(2L);

        // When
        AiLeadScoreDto scoreDto = aiLeadScoringService.scoreLead(emptyLead);

        // Then
        assertNotNull(scoreDto);
        // With no factors available, confidence should be 0%
        assertEquals(BigDecimal.ZERO, scoreDto.getConfidence());
    }
}