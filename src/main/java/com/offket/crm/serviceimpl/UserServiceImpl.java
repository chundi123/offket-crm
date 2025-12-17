package com.offket.crm.serviceimpl;

import com.offket.crm.dto.PageResponse;
import com.offket.crm.dto.user.UpdatePasswordRequest;
import com.offket.crm.dto.user.UserDto;
import com.offket.crm.dto.user.UserSummaryDto;
import com.offket.crm.exception.UserConflictException;
import com.offket.crm.exception.UserNotFoundException;
import com.offket.crm.model.Role;
import com.offket.crm.model.User;
import com.offket.crm.repository.UserRepository;
import com.offket.crm.repository.RoleRepository;
import com.offket.crm.repository.DealRepository;
import com.offket.crm.repository.LeadRepository;
import com.offket.crm.repository.TicketRepository;
import com.offket.crm.repository.TaskRepository;
import com.offket.crm.repository.ContactRepository;
import com.offket.crm.repository.NotificationRepository;
import com.offket.crm.service.UserService;
import com.offket.crm.service.SecurityService;
import com.offket.crm.service.AuditLogService;
import com.offket.crm.util.AuditLogHelper;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecurityService securityService;
    private final AuditLogService auditLogService;
    private final DealRepository dealRepository;
    private final LeadRepository leadRepository;
    private final TicketRepository ticketRepository;
    private final TaskRepository taskRepository;
    private final ContactRepository contactRepository;
    private final NotificationRepository notificationRepository;

    public UserServiceImpl(UserRepository userRepository,
                          RoleRepository roleRepository,
                          PasswordEncoder passwordEncoder,
                          SecurityService securityService,
                          AuditLogService auditLogService,
                          DealRepository dealRepository,
                          LeadRepository leadRepository,
                          TicketRepository ticketRepository,
                          TaskRepository taskRepository,
                          ContactRepository contactRepository,
                          NotificationRepository notificationRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.securityService = securityService;
        this.auditLogService = auditLogService;
        this.dealRepository = dealRepository;
        this.leadRepository = leadRepository;
        this.ticketRepository = ticketRepository;
        this.taskRepository = taskRepository;
        this.contactRepository = contactRepository;
        this.notificationRepository = notificationRepository;
    }

    @Override
    public UserDto registerUser(UserDto userDto) {
        // Only admin can create users (not SUPER_ADMIN)
        if (!securityService.isAdmin() || securityService.isSuperAdmin()) {
            throw new AccessDeniedException("Only ADMIN users can create new users. SUPER_ADMIN cannot create users.");
        }
        
        // Check if email already exists
        if (userRepository.existsByEmail(userDto.getEmail())) {
            throw new UserConflictException("Email already exists: " + userDto.getEmail());
        }
        
        User currentAdmin = securityService.getCurrentUser();
        Long adminId = securityService.getAdminContextId(currentAdmin);
        
        // Validate that current user is an admin
        if (adminId == null || !adminId.equals(currentAdmin.getId())) {
            throw new AccessDeniedException("Only ADMIN users can create new users");
        }
        
        User user = new User();
        user.setUsername(userDto.getUsername());
        user.setEmail(userDto.getEmail());
        user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        user.setActive(userDto.isActive());
        user.setOrganizationId(userDto.getOrganizationId());
        user.setTeamId(userDto.getTeamId());

        Set<Role> roles = new HashSet<>();
        if (userDto.getRoles() != null) {
            for (String roleName : userDto.getRoles()) {
                Role role = roleRepository.findByName(roleName)
                        .orElseThrow(() -> new UserNotFoundException("Role not found: " + roleName));
                roles.add(role);
            }
        }
        user.setRoles(roles);
        
        // Set parent_admin_id for SALES and SUPPORT users (not for ADMIN)
        boolean isAdminRole = roles.stream()
                .anyMatch(r -> "ADMIN".equals(r.getName()) || "SUPER_ADMIN".equals(r.getName()));
        
        if (!isAdminRole) {
            // SALES and SUPPORT users must belong to the current admin
            user.setParentAdminId(adminId);
        } else {
            // ADMIN users don't have parent_admin_id (they are top-level)
            user.setParentAdminId(null);
        }

        User saved = userRepository.save(user);
        
        // Log audit trail
        AuditLogHelper.logCreate("USER", saved.getId(), saved, auditLogService, securityService);
        
        return UserDto.from(saved);
    }

    @Override
    public UserDto getUserById(Long id) {
        // Only admin can view user details
        if (!securityService.isAdmin()) {
            throw new AccessDeniedException("Only admin users can view user details");
        }
        
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + id));
        return UserDto.from(user);
    }

    @Override
    public UserDto getUserByEmail(String email) {
        // Only admin can view user details
        if (!securityService.isAdmin()) {
            throw new AccessDeniedException("Only admin users can view user details");
        }
        
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
        return UserDto.from(user);
    }

    @Override
    public PageResponse<UserSummaryDto> getAllUsers(Pageable pageable) {
        // Only admin can list users
        if (!securityService.isAdmin()) {
            throw new AccessDeniedException("Only admin users can list users");
        }
        
        User currentUser = securityService.getCurrentUser();
        Long adminContextId = securityService.getAdminContextId(currentUser);
        
        // Get all users in admin context
        List<User> contextUsers;
        if (adminContextId == null) {
            // SUPER_ADMIN - can see all users except other SUPER_ADMIN
            Page<User> allUsers = userRepository.findAll(pageable);
            contextUsers = allUsers.getContent().stream()
                .filter(user -> {
                    if (user.getRoles() == null || user.getRoles().isEmpty()) {
                        return false;
                    }
                    // Exclude SUPER_ADMIN users
                    return user.getRoles().stream()
                        .noneMatch(role -> "SUPER_ADMIN".equalsIgnoreCase(role.getName()));
                })
                .collect(java.util.stream.Collectors.toList());
        } else {
            // Regular ADMIN - only see users in their context
            // Get admin user and all users under them
            User admin = userRepository.findById(adminContextId)
                .orElseThrow(() -> new UserNotFoundException("Admin not found: " + adminContextId));
            
            List<User> usersUnderAdmin = userRepository.findByParentAdminId(adminContextId);
            contextUsers = new java.util.ArrayList<>();
            contextUsers.add(admin); // Include admin itself
            contextUsers.addAll(usersUnderAdmin); // Add all sales/support users
        }
        
        // Filter to exclude admins from display (only show sales and support)
        List<User> filteredUsers = contextUsers.stream()
            .filter(user -> {
                if (user.getRoles() == null || user.getRoles().isEmpty()) {
                    return false;
                }
                // Exclude admins and super admins - only show SALES and SUPPORT
                return user.getRoles().stream()
                    .noneMatch(role -> "ADMIN".equalsIgnoreCase(role.getName()) || 
                                      "SUPER_ADMIN".equalsIgnoreCase(role.getName()));
            })
            .collect(java.util.stream.Collectors.toList());
        
        // Create a custom page response with filtered users
        // Apply pagination manually
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filteredUsers.size());
        List<User> paginatedUsers = start < filteredUsers.size() ? 
            filteredUsers.subList(start, end) : java.util.Collections.emptyList();
        
        return new PageResponse<UserSummaryDto>(
            paginatedUsers.stream().map(user -> {
                UserSummaryDto dto = UserSummaryDto.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .active(user.isActive())
                    .build();
                
                // Add role information
                if (user.getRoles() != null && !user.getRoles().isEmpty()) {
                    java.util.Set<String> roleNames = user.getRoles().stream()
                        .map(com.offket.crm.model.Role::getName)
                        .collect(java.util.stream.Collectors.toSet());
                    dto.setRoles(roleNames);
                    // Set primary role (first role) for display
                    String primaryRole = roleNames.iterator().next();
                    dto.setRole(primaryRole);
                }
                return dto;
            }).toList(),
            pageable.getPageNumber(),
            pageable.getPageSize(),
            (long) filteredUsers.size(),
            (int) Math.ceil((double) filteredUsers.size() / pageable.getPageSize())
        );
    }

    @Override
    public PageResponse<UserSummaryDto> searchUsers(String search, Boolean active, Pageable pageable) {
        // Only admin can search users
        if (!securityService.isAdmin()) {
            throw new AccessDeniedException("Only admin users can search users");
        }
        
        User currentUser = securityService.getCurrentUser();
        Long adminContextId = securityService.getAdminContextId(currentUser);
        
        // Get all users in admin context first
        List<User> contextUsers;
        if (adminContextId == null) {
            // SUPER_ADMIN - search all users except SUPER_ADMIN
            Page<User> allUsers = userRepository.searchUsers(search, active, pageable);
            contextUsers = allUsers.getContent().stream()
                .filter(user -> {
                    if (user.getRoles() == null || user.getRoles().isEmpty()) {
                        return false;
                    }
                    return user.getRoles().stream()
                        .noneMatch(role -> "SUPER_ADMIN".equalsIgnoreCase(role.getName()));
                })
                .collect(java.util.stream.Collectors.toList());
        } else {
            // Regular ADMIN - search only users in their context
            User admin = userRepository.findById(adminContextId)
                .orElseThrow(() -> new UserNotFoundException("Admin not found: " + adminContextId));
            
            List<User> usersUnderAdmin = userRepository.findByParentAdminId(adminContextId);
            contextUsers = new java.util.ArrayList<>();
            contextUsers.add(admin);
            contextUsers.addAll(usersUnderAdmin);
            
            // Apply search filter manually
            if (search != null && !search.trim().isEmpty()) {
                String searchLower = search.toLowerCase();
                contextUsers = contextUsers.stream()
                    .filter(user -> 
                        (user.getUsername() != null && user.getUsername().toLowerCase().contains(searchLower)) ||
                        (user.getEmail() != null && user.getEmail().toLowerCase().contains(searchLower)) ||
                        (user.getRoles() != null && user.getRoles().stream()
                            .anyMatch(role -> role.getName().toLowerCase().contains(searchLower)))
                    )
                    .collect(java.util.stream.Collectors.toList());
            }
            
            // Apply active filter
            if (active != null) {
                contextUsers = contextUsers.stream()
                    .filter(user -> user.isActive() == active)
                    .collect(java.util.stream.Collectors.toList());
            }
        }
        
        // Exclude admins and super admins - only show SALES and SUPPORT users
        List<User> filteredUsers = contextUsers.stream()
            .filter(user -> {
                if (user.getRoles() == null || user.getRoles().isEmpty()) {
                    return false;
                }
                return user.getRoles().stream()
                    .noneMatch(role -> "ADMIN".equalsIgnoreCase(role.getName()) || 
                                      "SUPER_ADMIN".equalsIgnoreCase(role.getName()));
            })
            .collect(java.util.stream.Collectors.toList());
        
        // Apply pagination manually
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filteredUsers.size());
        List<User> paginatedUsers = start < filteredUsers.size() ? 
            filteredUsers.subList(start, end) : java.util.Collections.emptyList();
        
        return new PageResponse<UserSummaryDto>(
            paginatedUsers.stream().map(user -> {
                UserSummaryDto dto = UserSummaryDto.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .active(user.isActive())
                    .build();
                
                // Add role information
                if (user.getRoles() != null && !user.getRoles().isEmpty()) {
                    java.util.Set<String> roleNames = user.getRoles().stream()
                        .map(com.offket.crm.model.Role::getName)
                        .collect(java.util.stream.Collectors.toSet());
                    dto.setRoles(roleNames);
                    // Set primary role (first role) for display
                    String primaryRole = roleNames.iterator().next();
                    dto.setRole(primaryRole);
                }
                return dto;
            }).toList(),
            pageable.getPageNumber(),
            pageable.getPageSize(),
            (long) filteredUsers.size(),
            (int) Math.ceil((double) filteredUsers.size() / pageable.getPageSize())
        );
    }

    @Override
    public UserDto updateUser(Long id, UserDto userDto) {
        // Only admin can update users
        if (!securityService.isAdmin()) {
            throw new AccessDeniedException("Only admin users can update users");
        }
        
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + id));

        // Store old user state for audit logging (including roles)
        User oldUser = new User();
        oldUser.setId(user.getId());
        oldUser.setUsername(user.getUsername());
        oldUser.setEmail(user.getEmail());
        oldUser.setActive(user.isActive());
        oldUser.setOrganizationId(user.getOrganizationId());
        oldUser.setTeamId(user.getTeamId());
        if (user.getRoles() != null) {
            oldUser.setRoles(new HashSet<>(user.getRoles()));
        }

        // Check if email is being changed and if it already exists
        if (!user.getEmail().equals(userDto.getEmail()) && userRepository.existsByEmail(userDto.getEmail())) {
            throw new UserConflictException("Email already exists: " + userDto.getEmail());
        }

        user.setUsername(userDto.getUsername());
        user.setEmail(userDto.getEmail());
        
        // Only update password if provided
        if (userDto.getPassword() != null && !userDto.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        }
        
        user.setActive(userDto.isActive());
        user.setOrganizationId(userDto.getOrganizationId());
        user.setTeamId(userDto.getTeamId());

        Set<Role> roles = new HashSet<>();
        if (userDto.getRoles() != null) {
            for (String roleName : userDto.getRoles()) {
                Role role = roleRepository.findByName(roleName)
                        .orElseThrow(() -> new UserNotFoundException("Role not found: " + roleName));
                roles.add(role);
            }
        }
        user.setRoles(roles);

        User saved = userRepository.save(user);
        
        // Log audit trail (including role changes)
        AuditLogHelper.logUpdate("USER", saved.getId(), oldUser, saved, auditLogService, securityService);
        
        return UserDto.from(saved);
    }

    @Override
    public UserDto updatePassword(Long id, UpdatePasswordRequest passwordRequest) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + id));
        
        // Check if current user is trying to update their own password or if admin is updating
        if (!securityService.isAdmin() && !securityService.getCurrentUser().getId().equals(id)) {
            throw new AccessDeniedException("You can only update your own password");
        }
        
        // Verify current password
        if (!passwordEncoder.matches(passwordRequest.getCurrentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        
        // Update password
        user.setPassword(passwordEncoder.encode(passwordRequest.getNewPassword()));
        User saved = userRepository.save(user);
        return UserDto.from(saved);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        // Only admin can delete users
        if (!securityService.isAdmin()) {
            throw new AccessDeniedException("Only admin users can delete users");
        }
        
        User currentUser = securityService.getCurrentUser();
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + id));
        
        // Check if user is SUPER_ADMIN or ADMIN
        boolean isSuperAdmin = user.getRoles() != null && user.getRoles().stream()
            .anyMatch(role -> "SUPER_ADMIN".equalsIgnoreCase(role.getName()));
        boolean isAdmin = user.getRoles() != null && user.getRoles().stream()
            .anyMatch(role -> "ADMIN".equalsIgnoreCase(role.getName()));
        
        // SUPER_ADMIN can delete ADMIN users, but not themselves or other SUPER_ADMIN
        if (securityService.isSuperAdmin()) {
            if (isSuperAdmin) {
                throw new IllegalStateException("Cannot delete super admin users. Cannot delete yourself or other super admins.");
            }
            // SUPER_ADMIN can delete ADMIN users
            if (isAdmin) {
                // Allow deletion - proceed
            }
        } else {
            // Regular ADMIN cannot delete admins or super admins
            if (isAdmin || isSuperAdmin) {
                throw new IllegalStateException("Cannot delete admin users. Only super admin can delete admins.");
            }
        }
        
        // Prevent deleting yourself
        if (currentUser.getId().equals(id)) {
            throw new IllegalStateException("Cannot delete yourself");
        }
        
        // Log audit trail before deletion
        AuditLogHelper.logDelete("USER", id, user, auditLogService, securityService);
        
        // Delete all related entities before deleting the user
        // Order matters due to foreign key constraints
        
        // 1. Delete all tickets first (they might reference deals)
        List<com.offket.crm.model.Ticket> tickets = ticketRepository.findByAssignedToId(id);
        if (!tickets.isEmpty()) {
            ticketRepository.deleteAll(tickets);
            ticketRepository.flush(); // Flush to ensure deletion is committed
        }
        
        // 2. Delete all deals owned by this user (after tickets that might reference them)
        List<com.offket.crm.model.Deal> deals = dealRepository.findByOwnerId(id);
        if (!deals.isEmpty()) {
            dealRepository.deleteAll(deals);
            dealRepository.flush(); // Flush to ensure deletion is committed
        }
        
        // 3. Delete all leads created by or assigned to this user
        List<com.offket.crm.model.Lead> leads = leadRepository.findByLeadCreatorIdOrAssignedToId(id, id);
        if (!leads.isEmpty()) {
            leadRepository.deleteAll(leads);
            leadRepository.flush(); // Flush to ensure deletion is committed
        }
        
        // 4. Delete all tasks assigned to this user
        List<com.offket.crm.model.Task> tasks = taskRepository.findByAssignedToId(id);
        if (!tasks.isEmpty()) {
            taskRepository.deleteAll(tasks);
            taskRepository.flush(); // Flush to ensure deletion is committed
        }
        
        // 5. Delete all contacts owned by this user
        List<com.offket.crm.model.Contact> contacts = contactRepository.findByOwnerId(id);
        if (!contacts.isEmpty()) {
            contactRepository.deleteAll(contacts);
            contactRepository.flush(); // Flush to ensure deletion is committed
        }
        
        // 6. Delete all notifications for this user
        List<com.offket.crm.model.Notification> notifications = notificationRepository.findByUserId(id);
        if (!notifications.isEmpty()) {
            notificationRepository.deleteAll(notifications);
            notificationRepository.flush(); // Flush to ensure deletion is committed
        }
        
        // 7. If this is an admin, delete all child users (sales/support users with this admin as parent)
        if (isAdmin) {
            List<User> childUsers = userRepository.findByParentAdminId(id);
            for (User childUser : childUsers) {
                // Recursively delete child user (this will handle their related entities too)
                deleteUser(childUser.getId());
            }
        }
        
        // Flush all pending changes before deleting the user
        userRepository.flush();
        
        // Finally, delete the user
        userRepository.deleteById(id);
    }

    @Override
    public UserDto activateUser(Long id) {
        // Only admin can activate users
        if (!securityService.isAdmin()) {
            throw new AccessDeniedException("Only admin users can activate users");
        }
        
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + id));
        user.setActive(true);
        User saved = userRepository.save(user);
        return UserDto.from(saved);
    }

    @Override
    public UserDto deactivateUser(Long id) {
        // Only admin can deactivate users
        if (!securityService.isAdmin()) {
            throw new AccessDeniedException("Only admin users can deactivate users");
        }
        
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + id));
                
        // Check if this is the last active admin
        if (securityService.isAdmin(user) && countActiveAdmins() <= 1) {
            throw new IllegalStateException("Cannot deactivate the last active admin user");
        }
        
        user.setActive(false);
        User saved = userRepository.save(user);
        return UserDto.from(saved);
    }

    @Override
    public UserDto pauseAdmin(Long id) {
        // Only super admin can pause admins
        if (!securityService.isSuperAdmin()) {
            throw new AccessDeniedException("Only super admin can pause admins");
        }
        
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + id));
        
        // Check if user is an admin
        boolean isAdmin = user.getRoles() != null && user.getRoles().stream()
            .anyMatch(role -> "ADMIN".equalsIgnoreCase(role.getName()));
        
        if (!isAdmin) {
            throw new IllegalStateException("Can only pause admin users");
        }
        
        // Prevent pausing super admin
        boolean isSuperAdmin = user.getRoles() != null && user.getRoles().stream()
            .anyMatch(role -> "SUPER_ADMIN".equalsIgnoreCase(role.getName()));
        if (isSuperAdmin) {
            throw new IllegalStateException("Cannot pause super admin users");
        }
        
        user.setPaused(true);
        User saved = userRepository.save(user);
        
        // Log audit trail
        User currentUser = securityService.getCurrentUser();
        auditLogService.logEntityChange("USER", id, "paused", "false", "true", 
            currentUser.getId(), currentUser.getUsername());
        
        return UserDto.from(saved);
    }

    @Override
    public UserDto unpauseAdmin(Long id) {
        // Only super admin can unpause admins
        if (!securityService.isSuperAdmin()) {
            throw new AccessDeniedException("Only super admin can unpause admins");
        }
        
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + id));
        
        // Check if user is an admin
        boolean isAdmin = user.getRoles() != null && user.getRoles().stream()
            .anyMatch(role -> "ADMIN".equalsIgnoreCase(role.getName()));
        
        if (!isAdmin) {
            throw new IllegalStateException("Can only unpause admin users");
        }
        
        user.setPaused(false);
        User saved = userRepository.save(user);
        
        // Log audit trail
        User currentUser = securityService.getCurrentUser();
        auditLogService.logEntityChange("USER", id, "paused", "true", "false", 
            currentUser.getId(), currentUser.getUsername());
        
        return UserDto.from(saved);
    }
    
    @Override
    @Transactional(readOnly = true)
    public java.util.List<UserSummaryDto> getUsersByAdminId(Long adminId) {
        // Only SUPER_ADMIN can access this
        if (!securityService.isSuperAdmin()) {
            throw new org.springframework.security.access.AccessDeniedException("Only SUPER_ADMIN can view users by admin ID");
        }
        
        // Verify the admin exists
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new com.offket.crm.exception.ResourceNotFoundException("Admin not found with ID: " + adminId));
        
        // Check if the user is actually an admin
        boolean isAdmin = admin.getRoles().stream()
                .anyMatch(role -> "ADMIN".equals(role.getName()) || "SUPER_ADMIN".equals(role.getName()));
        if (!isAdmin) {
            throw new IllegalArgumentException("User with ID " + adminId + " is not an admin");
        }
        
        // Get all users under this admin
        java.util.List<User> users = userRepository.findByParentAdminId(adminId);
        
        return users.stream()
                .map(user -> {
                    UserSummaryDto dto = new UserSummaryDto();
                    dto.setId(user.getId());
                    dto.setUsername(user.getUsername());
                    dto.setEmail(user.getEmail());
                    dto.setActive(user.isActive());
                    dto.setRoles(user.getRoles().stream()
                            .map(com.offket.crm.model.Role::getName)
                            .collect(java.util.stream.Collectors.toSet()));
                    return dto;
                })
                .collect(java.util.stream.Collectors.toList());
    }

    public java.util.List<UserSummaryDto> getUsersByRole(String role) {
        // Normalize role name (handle both "SALES" and "SALE")
        String normalizedRole = role.toUpperCase();
        if ("SALE".equals(normalizedRole)) {
            normalizedRole = "SALES";
        }
        
        java.util.List<User> users = userRepository.findUsersByRoleName(normalizedRole);
        return users.stream()
                .filter(User::isActive) // Only return active users
                .map(user -> {
                    UserSummaryDto dto = new UserSummaryDto();
                    dto.setId(user.getId());
                    dto.setUsername(user.getUsername());
                    dto.setEmail(user.getEmail());
                    dto.setActive(user.isActive());
                    // Note: Role is not included in UserSummaryDto, but we're already filtering by role
                    return dto;
                })
                .collect(java.util.stream.Collectors.toList());
    }
    
    private long countActiveAdmins() {
        return userRepository.countByRolesContainingAndActiveTrue("ADMIN");
    }
    
    @Override
    @org.springframework.transaction.annotation.Transactional
    public int cleanupAllUsersExceptSuperAdmin() {
        // Only SUPER_ADMIN can perform this operation
        if (!securityService.isSuperAdmin()) {
            throw new AccessDeniedException("Only SUPER_ADMIN can perform database cleanup");
        }
        
        // Find super admin user (by email or username)
        User superAdmin = userRepository.findByEmail("chandramohan4854@gmail.com")
            .orElseGet(() -> {
                return userRepository.findAll().stream()
                    .filter(u -> "ChandraMohan".equals(u.getUsername()))
                    .findFirst()
                    .orElse(null);
            });
        
        if (superAdmin == null) {
            throw new IllegalStateException("Super admin user not found. Cannot proceed with cleanup.");
        }
        
        // Verify super admin has SUPER_ADMIN role
        boolean isSuperAdmin = superAdmin.getRoles() != null && 
            superAdmin.getRoles().stream()
                .anyMatch(role -> "SUPER_ADMIN".equals(role.getName()));
        
        if (!isSuperAdmin) {
            throw new IllegalStateException("User identified as super admin does not have SUPER_ADMIN role. Cannot proceed with cleanup.");
        }
        
        Long superAdminId = superAdmin.getId();
        
        // Get all users except super admin
        List<User> allUsers = userRepository.findAll();
        List<User> usersToDelete = allUsers.stream()
            .filter(user -> !user.getId().equals(superAdminId))
            .collect(java.util.stream.Collectors.toList());
        
        int deletedCount = 0;
        
        // Delete each user (this will cascade delete user_roles due to ON DELETE CASCADE)
        for (User user : usersToDelete) {
            try {
                // Log audit trail before deletion
                AuditLogHelper.logDelete("USER", user.getId(), user, auditLogService, securityService);
                
                // Delete the user
                userRepository.deleteById(user.getId());
                deletedCount++;
            } catch (Exception e) {
                // Log error but continue with other deletions
                System.err.println("Error deleting user " + user.getId() + " (" + user.getEmail() + "): " + e.getMessage());
            }
        }
        
        return deletedCount;
    }
}