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

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPER_ADMIN')")
@Tag(name = "User Management", description = "APIs for managing users")
public class UserController {

    @Autowired
    private UserService userService;

    // CREATE USER
    @PostMapping
    @Operation(summary = "Create a new user", description = "Creates a new user with the provided details")
    public ResponseEntity<UserDto> createUser(@Valid @RequestBody UserDto userDto) {
        UserDto created = userService.registerUser(userDto);
        return ResponseEntity.status(201).body(created);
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
    public ResponseEntity<UserDto> updateUser(
            @Parameter(description = "ID of the user to update") @PathVariable Long id,
            @Valid @RequestBody UserDto userDto) {
        UserDto updated = userService.updateUser(id, userDto);
        return ResponseEntity.ok(updated);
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
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "ID of the user to delete") @PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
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
}