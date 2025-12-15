package com.offket.crm.service;

import com.offket.crm.dto.PageResponse;
import com.offket.crm.dto.user.UpdatePasswordRequest;
import com.offket.crm.dto.user.UserDto;
import com.offket.crm.dto.user.UserSummaryDto;
import com.offket.crm.exception.UserConflictException;
import com.offket.crm.exception.UserNotFoundException;
import com.offket.crm.model.Role;
import com.offket.crm.model.User;
import com.offket.crm.repository.RoleRepository;
import com.offket.crm.repository.UserRepository;
import com.offket.crm.serviceimpl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private SecurityService securityService;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;
    private Role testRole;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setPassword("encodedPassword");
        testUser.setActive(true);

        testRole = new Role();
        testRole.setId(1L);
        testRole.setName("ADMIN");
    }

    @Test
    void registerUser_Success() {
        // Given
        UserDto userDto = new UserDto();
        userDto.setUsername("testuser");
        userDto.setEmail("test@example.com");
        userDto.setPassword("password");
        userDto.setActive(true);
        userDto.setRoles(Collections.singleton("ADMIN"));

        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(roleRepository.findByName("ADMIN")).thenReturn(Optional.of(testRole));
        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(securityService.isAdmin()).thenReturn(true);

        // When
        UserDto result = userService.registerUser(userDto);

        // Then
        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        assertEquals("test@example.com", result.getEmail());
        assertTrue(result.isActive());

        verify(userRepository).existsByEmail("test@example.com");
        verify(roleRepository).findByName("ADMIN");
        verify(passwordEncoder).encode("password");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerUser_EmailAlreadyExists_ThrowsException() {
        // Given
        UserDto userDto = new UserDto();
        userDto.setUsername("testuser");
        userDto.setEmail("test@example.com");
        userDto.setPassword("password");

        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);
        when(securityService.isAdmin()).thenReturn(true);

        // When & Then
        assertThrows(UserConflictException.class, () -> userService.registerUser(userDto));
    }

    @Test
    void getUserById_Success() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(securityService.isAdmin()).thenReturn(true);

        // When
        UserDto result = userService.getUserById(1L);

        // Then
        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        assertEquals("test@example.com", result.getEmail());

        verify(userRepository).findById(1L);
    }

    @Test
    void getUserById_UserNotFound_ThrowsException() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        when(securityService.isAdmin()).thenReturn(true);

        // When & Then
        assertThrows(UserNotFoundException.class, () -> userService.getUserById(1L));
    }

    @Test
    void getAllUsers_Success() {
        // Given
        List<User> userList = Arrays.asList(testUser);
        Page<User> userPage = new PageImpl<>(userList);
        
        when(userRepository.findAll(any(Pageable.class))).thenReturn(userPage);
        when(securityService.isAdmin()).thenReturn(true);

        // When
        PageResponse<UserSummaryDto> result = userService.getAllUsers(Pageable.unpaged());

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("testuser", result.getContent().get(0).getUsername());
        assertEquals("test@example.com", result.getContent().get(0).getEmail());

        verify(userRepository).findAll(any(Pageable.class));
    }

    @Test
    void updateUser_Success() {
        // Given
        UserDto userDto = new UserDto();
        userDto.setUsername("updateduser");
        userDto.setEmail("updated@example.com");
        userDto.setActive(true);

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.existsByEmail("updated@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(securityService.isAdmin()).thenReturn(true);

        // When
        UserDto result = userService.updateUser(1L, userDto);

        // Then
        assertNotNull(result);
        assertEquals("updateduser", result.getUsername());
        assertEquals("updated@example.com", result.getEmail());

        verify(userRepository).findById(1L);
        verify(userRepository).existsByEmail("updated@example.com");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void updatePassword_Success() {
        // Given
        UpdatePasswordRequest passwordRequest = new UpdatePasswordRequest();
        passwordRequest.setCurrentPassword("oldPassword");
        passwordRequest.setNewPassword("newPassword");

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("oldPassword", "encodedPassword")).thenReturn(true);
        when(passwordEncoder.encode("newPassword")).thenReturn("newEncodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(securityService.isAdmin()).thenReturn(true);

        // When
        UserDto result = userService.updatePassword(1L, passwordRequest);

        // Then
        assertNotNull(result);
        verify(userRepository).findById(1L);
        verify(passwordEncoder).matches("oldPassword", "encodedPassword");
        verify(passwordEncoder).encode("newPassword");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void deleteUser_Success() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(securityService.isAdmin()).thenReturn(true);
        when(userRepository.countByRolesContainingAndActiveTrue("ADMIN")).thenReturn(2L); // More than 1 admin

        // When
        userService.deleteUser(1L);

        // Then
        verify(userRepository).deleteById(1L);
    }

    @Test
    void activateUser_Success() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(securityService.isAdmin()).thenReturn(true);

        // When
        UserDto result = userService.activateUser(1L);

        // Then
        assertNotNull(result);
        assertTrue(result.isActive());

        verify(userRepository).findById(1L);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void deactivateUser_Success() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.countByRolesContainingAndActiveTrue("ADMIN")).thenReturn(2L); // More than 1 admin
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(securityService.isAdmin()).thenReturn(true);

        // When
        UserDto result = userService.deactivateUser(1L);

        // Then
        assertNotNull(result);
        assertFalse(result.isActive());

        verify(userRepository).findById(1L);
        verify(userRepository).save(any(User.class));
    }
}