package com.offket.crm.controller;

import com.offket.crm.dto.PageResponse;
import com.offket.crm.dto.user.UpdatePasswordRequest;
import com.offket.crm.dto.user.UserDto;
import com.offket.crm.dto.user.UserSummaryDto;
import com.offket.crm.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPER_ADMIN')")
@Tag(name = "User Management", description = "APIs for managing users")
public class UserController {

    @Autowired
    private UserService userService;
    
    @Autowired
    private com.offket.crm.service.SecurityService securityService;

    // CREATE USER - Only ADMIN can create users (SUPER_ADMIN cannot)
    @PostMapping
    @Operation(summary = "Create a new user", description = "Creates a new user with the provided details. Only ADMIN can create users.")
    public ResponseEntity<Map<String, Object>> createUser(@Valid @RequestBody UserDto userDto) {
        // Check if current user is SUPER_ADMIN - they cannot create users
        if (securityService.isSuperAdmin()) {
            throw new org.springframework.security.access.AccessDeniedException("SUPER_ADMIN cannot create users. Only ADMIN accounts can register users.");
        }
        
        // Only ADMIN can create users
        if (!securityService.isAdmin()) {
            throw new org.springframework.security.access.AccessDeniedException("Only ADMIN users can create new users.");
        }
        
        UserDto created = userService.registerUser(userDto);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("data", created);
        result.put("message", "User registered successfully");
        return ResponseEntity.status(201).body(result);
    }

    // GET USER BY ID
    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID", description = "Retrieves a user's details by their ID")
    public ResponseEntity<UserDto> getUserById(
            @Parameter(description = "ID of the user to retrieve") @PathVariable Long id) {
        UserDto user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    // GET USER BY EMAIL
    @GetMapping("/email/{email}")
    @Operation(summary = "Get user by email", description = "Retrieves a user's details by their email")
    public ResponseEntity<UserDto> getUserByEmail(
            @Parameter(description = "Email of the user to retrieve") @PathVariable String email) {
        UserDto user = userService.getUserByEmail(email);
        return ResponseEntity.ok(user);
    }

    // GET ALL USERS WITH PAGINATION
    @GetMapping
    @Operation(summary = "Get all users", description = "Retrieves a paginated list of all users")
    public ResponseEntity<PageResponse<UserSummaryDto>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDir) {
        
        Pageable pageable;
        if (sortBy != null && !sortBy.isEmpty()) {
            Sort.Direction sortDirection = (sortDir != null && sortDir.equalsIgnoreCase("asc")) 
                ? Sort.Direction.ASC 
                : Sort.Direction.DESC;
            pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
        } else {
            pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        }
        
        PageResponse<UserSummaryDto> users = userService.getAllUsers(pageable);
        return ResponseEntity.ok(users);
    }

    // SEARCH USERS
    @GetMapping("/search")
    @Operation(summary = "Search users", description = "Searches users by username, email, or role with optional active status filter")
    public ResponseEntity<PageResponse<UserSummaryDto>> searchUsers(
            @Parameter(description = "Search term (username, email, or role)") @RequestParam(required = false) String search,
            @Parameter(description = "Filter by active status") @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDir) {
        
        Pageable pageable;
        if (sortBy != null && !sortBy.isEmpty()) {
            Sort.Direction sortDirection = (sortDir != null && sortDir.equalsIgnoreCase("asc")) 
                ? Sort.Direction.ASC 
                : Sort.Direction.DESC;
            pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
        } else {
            pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        }
        
        PageResponse<UserSummaryDto> users = userService.searchUsers(search, active, pageable);
        return ResponseEntity.ok(users);
    }

    // UPDATE USER
    @PutMapping("/{id}")
    @Operation(summary = "Update user", description = "Updates a user's details by their ID")
    public ResponseEntity<Map<String, Object>> updateUser(
            @Parameter(description = "ID of the user to update") @PathVariable Long id,
            @Valid @RequestBody UserDto userDto) {
        UserDto updated = userService.updateUser(id, userDto);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("data", updated);
        result.put("message", "User updated successfully");
        return ResponseEntity.ok(result);
    }

    // UPDATE USER PASSWORD
    @PutMapping("/{id}/password")
    @Operation(summary = "Update user password", description = "Updates a user's password by their ID")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPER_ADMIN') or #id == authentication.principal.id")
    public ResponseEntity<UserDto> updatePassword(
            @Parameter(description = "ID of the user to update") @PathVariable Long id,
            @Valid @RequestBody UpdatePasswordRequest passwordRequest) {
        UserDto updated = userService.updatePassword(id, passwordRequest);
        return ResponseEntity.ok(updated);
    }

    // DELETE USER
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user", description = "Deletes a user by their ID")
    public ResponseEntity<Map<String, Object>> deleteUser(
            @Parameter(description = "ID of the user to delete") @PathVariable Long id) {
        userService.deleteUser(id);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("message", "User deleted successfully");
        return ResponseEntity.ok(result);
    }

    // ACTIVATE USER
    @PutMapping("/{id}/activate")
    @Operation(summary = "Activate user", description = "Activates a user account by their ID")
    public ResponseEntity<UserDto> activateUser(
            @Parameter(description = "ID of the user to activate") @PathVariable Long id) {
        UserDto user = userService.activateUser(id);
        return ResponseEntity.ok(user);
    }

    // DEACTIVATE USER
    @PutMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate user", description = "Deactivates a user account by their ID")
    public ResponseEntity<UserDto> deactivateUser(
            @Parameter(description = "ID of the user to deactivate") @PathVariable Long id) {
        UserDto user = userService.deactivateUser(id);
        return ResponseEntity.ok(user);
    }

    // PAUSE ADMIN
    @PutMapping("/{id}/pause")
    @PreAuthorize("hasAuthority('ROLE_SUPER_ADMIN')")
    @Operation(summary = "Pause admin", description = "Pauses an admin user (typically due to subscription expiration). Only SUPER_ADMIN can perform this operation.")
    public ResponseEntity<Map<String, Object>> pauseAdmin(
            @Parameter(description = "ID of the admin to pause") @PathVariable Long id) {
        UserDto user = userService.pauseAdmin(id);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("message", "Admin paused successfully");
        result.put("user", user);
        return ResponseEntity.ok(result);
    }

    // UNPAUSE ADMIN
    @PutMapping("/{id}/unpause")
    @PreAuthorize("hasAuthority('ROLE_SUPER_ADMIN')")
    @Operation(summary = "Unpause admin", description = "Unpauses an admin user (typically after subscription renewal). Only SUPER_ADMIN can perform this operation.")
    public ResponseEntity<Map<String, Object>> unpauseAdmin(
            @Parameter(description = "ID of the admin to unpause") @PathVariable Long id) {
        UserDto user = userService.unpauseAdmin(id);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("message", "Admin unpaused successfully");
        result.put("user", user);
        return ResponseEntity.ok(result);
    }
    
    // GET USERS BY ROLE
    @GetMapping("/by-role/{role}")
    @Operation(summary = "Get users by role", description = "Retrieves all active users with the specified role")
    public ResponseEntity<List<UserSummaryDto>> getUsersByRole(
            @Parameter(description = "Role name (e.g., SALES, SUPPORT)") @PathVariable String role) {
        List<UserSummaryDto> users = userService.getUsersByRole(role);
        return ResponseEntity.ok(users);
    }
    
    // GET USERS BY ADMIN ID (Only for SUPER_ADMIN)
    @GetMapping("/by-admin/{adminId}")
    @PreAuthorize("hasAuthority('ROLE_SUPER_ADMIN')")
    @Operation(summary = "Get users by admin ID", description = "Retrieves all users (SALES and SUPPORT) under a specific admin. Only SUPER_ADMIN can access this.")
    public ResponseEntity<List<UserSummaryDto>> getUsersByAdminId(
            @Parameter(description = "ID of the admin") @PathVariable Long adminId) {
        List<UserSummaryDto> users = userService.getUsersByAdminId(adminId);
        return ResponseEntity.ok(users);
    }
    
    // CLEANUP ALL USERS EXCEPT SUPER ADMIN
    @PostMapping("/cleanup")
    @PreAuthorize("hasAuthority('ROLE_SUPER_ADMIN')")
    @Operation(summary = "Cleanup all users except super admin", 
               description = "Deletes all users (ADMIN, SALES, SUPPORT) except the super admin user. Only SUPER_ADMIN can perform this operation.")
    public ResponseEntity<java.util.Map<String, Object>> cleanupAllUsersExceptSuperAdmin() {
        int deletedCount = userService.cleanupAllUsersExceptSuperAdmin();
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("message", "Database cleanup completed successfully");
        response.put("deletedUsersCount", deletedCount);
        response.put("superAdminPreserved", true);
        return ResponseEntity.ok(response);
    }
}