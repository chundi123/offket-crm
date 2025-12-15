package com.offket.crm.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.crm.dto.auth.LoginRequest;
import com.offket.crm.dto.auth.AuthResponse;
import com.offket.crm.dto.lead.LeadRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.annotation.DirtiesContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class LeadControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String salesToken;

    @BeforeEach
    void setUp() throws Exception {
        // Login as admin to get token
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("admin@offket.com");
        loginRequest.setPassword("admin123");

        String loginResponse = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        AuthResponse authResponse = objectMapper.readValue(loginResponse, AuthResponse.class);
        salesToken = authResponse.getToken();
    }

    @Test
    void createLeadAndRetrieveScore_Success() throws Exception {
        // Given
        LeadRequest leadRequest = new LeadRequest();
        leadRequest.setTitle("Test Lead for AI Scoring");
        leadRequest.setSource("REFERRAL");
        leadRequest.setAmountEstimate(java.math.BigDecimal.valueOf(50000));

        // When - Create lead
        String createLeadResponse = mockMvc.perform(post("/api/leads")
                .header("Authorization", "Bearer " + salesToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(leadRequest)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        com.offket.crm.dto.lead.LeadResponse createdLead = objectMapper.readValue(createLeadResponse, com.offket.crm.dto.lead.LeadResponse.class);

        // Then - Retrieve AI score
        mockMvc.perform(get("/api/leads/{id}/score", createdLead.getId())
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.leadId").value(createdLead.getId()))
                .andExpect(jsonPath("$.score").exists())
                .andExpect(jsonPath("$.confidence").exists())
                .andExpect(jsonPath("$.modelVersion").value("v1.0"));
    }

    @Test
    void getAllLeads_Success() throws Exception {
        mockMvc.perform(get("/api/leads")
                .header("Authorization", "Bearer " + salesToken)
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void recalculateAllLeadScores_AsAdmin_Success() throws Exception {
        mockMvc.perform(post("/api/leads/recalculate-scores")
                .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isOk());
    }
}