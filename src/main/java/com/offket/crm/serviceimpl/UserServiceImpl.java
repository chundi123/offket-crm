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
import com.offket.crm.service.UserService;
import com.offket.crm.service.SecurityService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecurityService securityService;

    public UserServiceImpl(UserRepository userRepository,
                          RoleRepository roleRepository,
                          PasswordEncoder passwordEncoder,
                          SecurityService securityService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.securityService = securityService;
    }

    @Override
    public UserDto registerUser(UserDto userDto) {
        // Only admin can create users
        if (!securityService.isAdmin()) {
            throw new AccessDeniedException("Only admin users can create new users");
        }
        
        // Check if email already exists
        if (userRepository.existsByEmail(userDto.getEmail())) {
            throw new UserConflictException("Email already exists: " + userDto.getEmail());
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

        User saved = userRepository.save(user);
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
        
        Page<User> users = userRepository.findAll(pageable);
        return new PageResponse<UserSummaryDto>(
            users.getContent().stream().map(user -> new UserSummaryDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.isActive()
            )).toList(),
            users.getNumber(),
            users.getSize(),
            users.getTotalElements(),
            users.getTotalPages()
        );
    }

    @Override
    public PageResponse<UserSummaryDto> searchUsers(String search, Boolean active, Pageable pageable) {
        // Only admin can search users
        if (!securityService.isAdmin()) {
            throw new AccessDeniedException("Only admin users can search users");
        }
        
        Page<User> users = userRepository.searchUsers(search, active, pageable);
        return new PageResponse<UserSummaryDto>(
            users.getContent().stream().map(user -> new UserSummaryDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.isActive()
            )).toList(),
            users.getNumber(),
            users.getSize(),
            users.getTotalElements(),
            users.getTotalPages()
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
    public void deleteUser(Long id) {
        // Only admin can delete users
        if (!securityService.isAdmin()) {
            throw new AccessDeniedException("Only admin users can delete users");
        }
        
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + id));
                
        // Check if this is the last active admin
        if (securityService.isAdmin(user) && countActiveAdmins() <= 1 && user.isActive()) {
            throw new IllegalStateException("Cannot delete the last active admin user");
        }
        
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
    
    private long countActiveAdmins() {
        return userRepository.countByRolesContainingAndActiveTrue("ADMIN");
    }
}