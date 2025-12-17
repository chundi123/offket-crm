package com.offket.crm.serviceimpl;

import com.offket.crm.dto.auth.AuthResponse;
import com.offket.crm.dto.auth.OAuthRegistrationRequest;
import com.offket.crm.model.User;
import com.offket.crm.model.Role;
import com.offket.crm.repository.UserRepository;
import com.offket.crm.repository.RoleRepository;
import com.offket.crm.service.OAuth2Service;
import com.offket.crm.util.JwtUtil;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class OAuth2ServiceImpl implements OAuth2Service {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public OAuth2ServiceImpl(UserRepository userRepository, 
                            RoleRepository roleRepository,
                            JwtUtil jwtUtil,
                            @Lazy PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public AuthResponse processOAuth2User(String provider, OAuth2User oauth2User) {
        String providerId = getProviderId(provider, oauth2User);
        String email = getEmail(provider, oauth2User);
        String name = getName(provider, oauth2User);
        String pictureUrl = getPictureUrl(provider, oauth2User);

        // FIRST: Check if user exists by email (primary check)
        User user = null;
        if (email != null && !email.isEmpty()) {
            user = userRepository.findByEmail(email).orElse(null);
            
            if (user != null) {
                // User exists by email - check if they have roles (fully registered)
                if (user.getRoles() != null && !user.getRoles().isEmpty()) {
                    // User is fully registered - link OAuth account and login
                    user.setOauthProvider(provider);
                    user.setOauthProviderId(providerId);
                    user.setOauthName(name);
                    user.setOauthPictureUrl(pictureUrl);
                    user.setUpdatedAt(LocalDateTime.now());
                    user = userRepository.save(user);
                    
                    // Generate JWT token for existing registered user
                    // Extract role names as comma-separated string
                    String rolesString = user.getRoles().stream()
                            .map(Role::getName)
                            .collect(Collectors.joining(","));

                    String accessToken = jwtUtil.generateToken(user.getEmail(), rolesString);

                    // Extract role names
                    Set<String> roleNames = user.getRoles().stream()
                            .map(Role::getName)
                            .collect(Collectors.toSet());

                    return AuthResponse.builder()
                            .id(user.getId())
                            .username(user.getUsername())
                            .email(user.getEmail())
                            .token(accessToken)
                            .refreshToken(null)
                            .roles(roleNames)
                            .build();
                } else {
                    // User exists but not fully registered - redirect to registration
                    // Link OAuth account first
                    user.setOauthProvider(provider);
                    user.setOauthProviderId(providerId);
                    user.setOauthName(name);
                    user.setOauthPictureUrl(pictureUrl);
                    user = userRepository.save(user);
                    
                    return AuthResponse.builder()
                            .id(user.getId())
                            .username(user.getUsername())
                            .email(user.getEmail())
                            .token(null) // No token - registration pending
                            .refreshToken(null)
                            .roles(null)
                            .emailNotRegistered(true) // Email exists but not registered
                            .build();
                }
            }
        }

        // SECOND: Check if user exists by OAuth provider ID (for account linking)
        if (user == null) {
            user = userRepository.findByOauthProviderAndOauthProviderId(provider, providerId)
                    .orElse(null);
        }

        if (user == null) {
            // User doesn't exist - create pending user for registration
            user = createPendingOAuthUser(provider, providerId, email, name, pictureUrl);
            
            // Return response indicating registration is pending
            return AuthResponse.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .token(null) // No token yet - registration pending
                    .refreshToken(null)
                    .roles(null) // No roles yet
                    .emailNotRegistered(true) // Email not registered
                    .build();
        } else {
            // Existing OAuth user - check if registration is complete
            if (user.getPassword() == null || user.getRoles() == null || user.getRoles().isEmpty()) {
                // Registration not complete - return pending response
                user.setOauthName(name);
                user.setOauthPictureUrl(pictureUrl);
                user = userRepository.save(user);
                
                return AuthResponse.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .email(user.getEmail())
                        .token(null)
                        .refreshToken(null)
                        .roles(null)
                        .emailNotRegistered(true) // Registration pending
                        .build();
            }
            
            // Update OAuth info
            user.setOauthName(name);
            user.setOauthPictureUrl(pictureUrl);
            user.setUpdatedAt(LocalDateTime.now());
            user = userRepository.save(user);
        }

        // Generate JWT token for existing complete users
        // Extract role names as comma-separated string
        String rolesString = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.joining(","));

        String accessToken = jwtUtil.generateToken(user.getEmail(), rolesString);

        // Extract role names
        Set<String> roleNames = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        return AuthResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .token(accessToken)
                .refreshToken(null) // OAuth users don't need refresh tokens for now
                .roles(roleNames)
                .build();
    }
    
    @Override
    @Transactional
    public AuthResponse completeOAuthRegistration(OAuthRegistrationRequest request) {
        // Find user by OAuth provider and ID
        User user = userRepository.findByOauthProviderAndOauthProviderId(
                request.getOauthProvider().toUpperCase(), 
                request.getOauthProviderId())
                .orElseThrow(() -> new RuntimeException("OAuth user not found"));
        
        // Check if username is already taken by another user
        if (userRepository.existsByUsername(request.getUsername()) && 
            !user.getUsername().equals(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        
        // Update user with registration details
        // Auto-generate username from email if not provided
        String username = request.getUsername();
        if (username == null || username.trim().isEmpty()) {
            // Generate username from email (part before @)
            String email = user.getEmail();
            if (email != null && !email.isEmpty()) {
                username = email.split("@")[0];
                // Clean username (remove special characters)
                username = username.replaceAll("[^a-zA-Z0-9]", "");
                if (username.isEmpty()) {
                    username = user.getOauthProvider().toLowerCase() + "_" + user.getOauthProviderId().substring(0, Math.min(8, user.getOauthProviderId().length()));
                }
            } else {
                username = user.getOauthProvider().toLowerCase() + "_" + user.getOauthProviderId().substring(0, Math.min(8, user.getOauthProviderId().length()));
            }
            
            // Ensure username is unique
            String baseUsername = username;
            int counter = 1;
            while (userRepository.existsByUsername(username)) {
                username = baseUsername + counter;
                counter++;
            }
        }
        
        // Check if username is already taken by another user
        if (userRepository.existsByUsername(username) && !username.equals(user.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        
        // Set role
        String roleName = request.getRole().toUpperCase();
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new RuntimeException("Role not found: " + request.getRole()));
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);
        
        // Handle admin username linking (only for SALES/SUPPORT, not for ADMIN)
        if (!"ADMIN".equals(roleName)) {
            // ADMIN username is required for SALES/SUPPORT registration
            if (request.getAdminUsername() == null || request.getAdminUsername().trim().isEmpty()) {
                throw new RuntimeException("Admin username is required for SALES and SUPPORT registration. Please provide the admin's username.");
            }
            
            // Find admin by username
            User admin = userRepository.findByUsername(request.getAdminUsername())
                    .orElseThrow(() -> new RuntimeException("Admin not found with username: " + request.getAdminUsername() + ". Please check the admin username."));
            
            // Verify admin has ADMIN role (not SUPER_ADMIN)
            boolean isAdmin = admin.getRoles().stream()
                    .anyMatch(r -> "ADMIN".equals(r.getName()));
            
            if (!isAdmin) {
                throw new RuntimeException("The provided username does not belong to an ADMIN account. Only ADMIN accounts can have registered users.");
            }
            
            // Link user to admin
            user.setParentAdminId(admin.getId());
        }
        // ADMIN users don't need parent_admin_id (they are top-level)
        
        user.setUpdatedAt(LocalDateTime.now());
        user = userRepository.save(user);
        
        // Generate JWT token
        String rolesString = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.joining(","));

        String accessToken = jwtUtil.generateToken(user.getEmail(), rolesString);

        // Extract role names
        Set<String> roleNames = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        return AuthResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .token(accessToken)
                .refreshToken(null)
                .roles(roleNames)
                .build();
    }
    
    @Override
    public boolean isOAuthUserPendingRegistration(String provider, String providerId) {
        return userRepository.findByOauthProviderAndOauthProviderId(provider, providerId)
                .map(user -> user.getPassword() == null || 
                            user.getRoles() == null || 
                            user.getRoles().isEmpty())
                .orElse(false);
    }

    @Override
    public String getAuthorizationUrl(String provider) {
        // This will be handled by Spring Security OAuth2
        return "/api/auth/oauth2/authorize/" + provider.toLowerCase();
    }

    private User createPendingOAuthUser(String provider, String providerId, String email, String name, String pictureUrl) {
        User user = new User();
        
        // Generate unique username if email is not available
        String username;
        if (email != null && !email.isEmpty()) {
            username = email.split("@")[0];
            // Clean username (remove special characters)
            username = username.replaceAll("[^a-zA-Z0-9]", "");
            if (username.isEmpty()) {
                username = provider.toLowerCase() + "_" + providerId.substring(0, Math.min(8, providerId.length()));
            }
        } else {
            username = provider.toLowerCase() + "_" + providerId.substring(0, Math.min(8, providerId.length()));
        }
        
        // Ensure username is unique
        String baseUsername = username;
        int counter = 1;
        while (userRepository.existsByUsername(username)) {
            username = baseUsername + counter;
            counter++;
        }
        
        // Ensure email is unique or generate one
        String finalEmail = email;
        if (finalEmail == null || finalEmail.isEmpty()) {
            finalEmail = username + "@oauth.local";
        } else {
            // Check if email already exists (for account linking)
            if (userRepository.existsByEmail(finalEmail)) {
                // Email exists, this will be handled by the calling method
                // But we still need a unique email for this OAuth account
                finalEmail = username + "@oauth.local";
            }
        }
        
        user.setUsername(username);
        user.setEmail(finalEmail);
        // Set temporary password - will be replaced during registration completion
        // Use a secure random placeholder that will never be used for login
        user.setPassword(passwordEncoder.encode("OAUTH_TEMP_PASSWORD_" + providerId + "_" + System.currentTimeMillis()));
        user.setOauthProvider(provider.toUpperCase());
        user.setOauthProviderId(providerId);
        user.setOauthName(name);
        user.setOauthPictureUrl(pictureUrl);
        user.setActive(true);

        // Don't set role yet - user will select during registration completion
        // user.setRoles(null); // Will be set during registration completion

        // Set audit fields
        LocalDateTime now = LocalDateTime.now();
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        return userRepository.save(user);
    }

    private String getProviderId(String provider, OAuth2User oauth2User) {
        Map<String, Object> attributes = oauth2User.getAttributes();
        
        if ("GOOGLE".equalsIgnoreCase(provider)) {
            return (String) attributes.get("sub");
        } else if ("GITHUB".equalsIgnoreCase(provider)) {
            return String.valueOf(attributes.get("id"));
        }
        
        return String.valueOf(attributes.get("id"));
    }

    private String getEmail(String provider, OAuth2User oauth2User) {
        Map<String, Object> attributes = oauth2User.getAttributes();
        
        if ("GOOGLE".equalsIgnoreCase(provider)) {
            return (String) attributes.get("email");
        } else if ("GITHUB".equalsIgnoreCase(provider)) {
            // GitHub email might be in a different attribute or require additional API call
            String email = (String) attributes.get("email");
            if (email == null || email.isEmpty()) {
                // Try to get from email list (if available)
                @SuppressWarnings("unchecked")
                java.util.List<Map<String, Object>> emails = (java.util.List<Map<String, Object>>) attributes.get("emails");
                if (emails != null && !emails.isEmpty()) {
                    for (Map<String, Object> emailMap : emails) {
                        Object emailObj = emailMap.get("email");
                        if (emailObj != null) {
                            email = emailObj.toString();
                            break;
                        }
                    }
                }
            }
            // If still no email, try login as fallback
            if ((email == null || email.isEmpty()) && attributes.get("login") != null) {
                email = attributes.get("login").toString() + "@users.noreply.github.com";
            }
            return email;
        }
        
        return (String) attributes.get("email");
    }

    private String getName(String provider, OAuth2User oauth2User) {
        Map<String, Object> attributes = oauth2User.getAttributes();
        
        if ("GOOGLE".equalsIgnoreCase(provider)) {
            return (String) attributes.get("name");
        } else if ("GITHUB".equalsIgnoreCase(provider)) {
            return (String) attributes.get("name");
        }
        
        return (String) attributes.get("name");
    }

    private String getPictureUrl(String provider, OAuth2User oauth2User) {
        Map<String, Object> attributes = oauth2User.getAttributes();
        
        if ("GOOGLE".equalsIgnoreCase(provider)) {
            return (String) attributes.get("picture");
        } else if ("GITHUB".equalsIgnoreCase(provider)) {
            return (String) attributes.get("avatar_url");
        }
        
        return (String) attributes.get("picture");
    }
}

