package com.offket.crm.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.crm.dto.auth.LoginRequest;
import com.offket.crm.dto.auth.AuthResponse;
import com.offket.crm.dto.user.UserDto;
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
public class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String adminToken;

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
        adminToken = authResponse.getToken();
    }

    @Test
    void createUser_Success() throws Exception {
        UserDto userDto = new UserDto();
        userDto.setUsername("testuser");
        userDto.setEmail("testuser@example.com");
        userDto.setPassword("password123");
        userDto.setActive(true);

        mockMvc.perform(post("/api/users")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.email").value("testuser@example.com"));
    }

    @Test
    void getAllUsers_Success() throws Exception {
        mockMvc.perform(get("/api/users")
                .header("Authorization", "Bearer " + adminToken)
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void searchUsers_Success() throws Exception {
        mockMvc.perform(get("/api/users/search")
                .header("Authorization", "Bearer " + adminToken)
                .param("search", "admin")
                .param("active", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void getUserById_Success() throws Exception {
        // First create a user
        UserDto userDto = new UserDto();
        userDto.setUsername("testuser2");
        userDto.setEmail("testuser2@example.com");
        userDto.setPassword("password123");
        userDto.setActive(true);

        String createUserResponse = mockMvc.perform(post("/api/users")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        UserDto createdUser = objectMapper.readValue(createUserResponse, UserDto.class);

        // Then get the user by ID
        mockMvc.perform(get("/api/users/{id}", createdUser.getId())
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("testuser2"));
    }

    @Test
    void updateUser_Success() throws Exception {
        // First create a user
        UserDto userDto = new UserDto();
        userDto.setUsername("testuser3");
        userDto.setEmail("testuser3@example.com");
        userDto.setPassword("password123");
        userDto.setActive(true);

        String createUserResponse = mockMvc.perform(post("/api/users")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        UserDto createdUser = objectMapper.readValue(createUserResponse, UserDto.class);

        // Then update the user
        UserDto updateUserDto = new UserDto();
        updateUserDto.setUsername("updateduser");
        updateUserDto.setEmail("updateduser@example.com");
        updateUserDto.setActive(true);

        mockMvc.perform(put("/api/users/{id}", createdUser.getId())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateUserDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("updateduser"));
    }

    @Test
    void activateUser_Success() throws Exception {
        // First create a user and deactivate it
        UserDto userDto = new UserDto();
        userDto.setUsername("testuser4");
        userDto.setEmail("testuser4@example.com");
        userDto.setPassword("password123");
        userDto.setActive(false);

        String createUserResponse = mockMvc.perform(post("/api/users")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        UserDto createdUser = objectMapper.readValue(createUserResponse, UserDto.class);

        // Then activate the user
        mockMvc.perform(put("/api/users/{id}/activate", createdUser.getId())
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void deactivateUser_Success() throws Exception {
        // First create a user
        UserDto userDto = new UserDto();
        userDto.setUsername("testuser5");
        userDto.setEmail("testuser5@example.com");
        userDto.setPassword("password123");
        userDto.setActive(true);

        String createUserResponse = mockMvc.perform(post("/api/users")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        UserDto createdUser = objectMapper.readValue(createUserResponse, UserDto.class);

        // Then deactivate the user
        mockMvc.perform(put("/api/users/{id}/deactivate", createdUser.getId())
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
    }
}