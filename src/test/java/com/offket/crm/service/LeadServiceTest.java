package com.offket.crm.service;

import com.offket.crm.dto.deal.DealResponse;
import com.offket.crm.model.Lead;
import com.offket.crm.repository.LeadRepository;
import com.offket.crm.serviceimpl.LeadServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LeadServiceTest {

    @Mock
    private LeadRepository leadRepository;

    @Mock
    private UserService userService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private LeadServiceImpl leadService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void convertLeadToDeal_shouldConvertLeadToDeal() {
        // Given
        Long leadId = 1L;
        String performedBy = "testUser";
        Lead lead = new Lead();
        lead.setId(leadId);
        lead.setTitle("Test Lead");
        lead.setAmountEstimate(java.math.BigDecimal.valueOf(1000));

        when(leadRepository.findById(leadId)).thenReturn(Optional.of(lead));

        // When
        DealResponse dealResponse = leadService.convertLeadToDeal(leadId, performedBy);

        // Then
        assertNotNull(dealResponse);
        assertEquals("Deal from Lead: Test Lead", dealResponse.getTitle());
        assertEquals(java.math.BigDecimal.valueOf(1000), dealResponse.getAmount());

        verify(leadRepository, times(1)).findById(leadId);
    }

    @Test
    void convertLeadToDeal_shouldThrowExceptionWhenLeadNotFound() {
        // Given
        Long leadId = 1L;
        String performedBy = "testUser";

        when(leadRepository.findById(leadId)).thenReturn(Optional.empty());

        // When & Then
        jakarta.persistence.EntityNotFoundException exception = assertThrows(
                jakarta.persistence.EntityNotFoundException.class,
                () -> leadService.convertLeadToDeal(leadId, performedBy)
        );

        assertEquals("Lead not found: " + leadId, exception.getMessage());
        verify(leadRepository, times(1)).findById(leadId);
    }
}