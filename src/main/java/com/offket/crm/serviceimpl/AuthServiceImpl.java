package com.offket.crm.serviceimpl;

import com.offket.crm.dto.auth.LoginRequest;
import com.offket.crm.dto.auth.RegisterRequest;
import com.offket.crm.dto.auth.AuthResponse;
import com.offket.crm.dto.auth.RefreshTokenRequest;
import com.offket.crm.dto.auth.VerificationCodeRequest;
import com.offket.crm.dto.auth.VerifyCodeRequest;
import com.offket.crm.dto.auth.ResetPasswordRequest;
import com.offket.crm.service.VerificationCodeService;
import com.offket.crm.service.EmailService;
import com.offket.crm.model.User;
import com.offket.crm.model.Role;
import com.offket.crm.model.RefreshToken;
import com.offket.crm.model.TokenBlacklist;
import com.offket.crm.repository.UserRepository;
import com.offket.crm.repository.RoleRepository;
import com.offket.crm.repository.RefreshTokenRepository;
import com.offket.crm.repository.TokenBlacklistRepository;
import com.offket.crm.service.AuthService;
import com.offket.crm.service.AuditLogService;
import com.offket.crm.service.SubscriptionService;
import com.offket.crm.util.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenBlacklistRepository tokenBlacklistRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final VerificationCodeService verificationCodeService;
    private final EmailService emailService;
    private final AuditLogService auditLogService;
    private final com.offket.crm.service.SecurityService securityService;
    private final SubscriptionService subscriptionService;

    public AuthServiceImpl(UserRepository userRepository,
                          RoleRepository roleRepository,
                          RefreshTokenRepository refreshTokenRepository,
                          TokenBlacklistRepository tokenBlacklistRepository,
                          PasswordEncoder passwordEncoder,
                          AuthenticationManager authenticationManager,
                          JwtUtil jwtUtil,
                          VerificationCodeService verificationCodeService,
                          EmailService emailService,
                          AuditLogService auditLogService,
                          com.offket.crm.service.SecurityService securityService,
                          SubscriptionService subscriptionService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.tokenBlacklistRepository = tokenBlacklistRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.verificationCodeService = verificationCodeService;
        this.emailService = emailService;
        this.auditLogService = auditLogService;
        this.securityService = securityService;
        this.subscriptionService = subscriptionService;
    }

    @Override
    public AuthResponse register(RegisterRequest registerRequest) {
        // Check if email already exists
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new RuntimeException("This email is already registered. Please use a different email or sign in.");
        }

        // Set role - default to SALE if not provided or invalid
        String roleName = "SALE";
        if (registerRequest.getRole() != null && !registerRequest.getRole().isEmpty()) {
            roleName = registerRequest.getRole().toUpperCase();
        }
        
        // Validate role name - ADMIN, SALES, and SUPPORT can register
        if (!("ADMIN".equals(roleName) || "SALE".equals(roleName) || "SALES".equals(roleName) || "SUPPORT".equals(roleName))) {
            throw new RuntimeException("Invalid role. Only ADMIN, SALES, and SUPPORT roles can register.");
        }
        
        // Generate unique username for the new user (based on email)
        String baseUsername = registerRequest.getEmail().split("@")[0];
        String newUsername = baseUsername;
        int counter = 1;
        while (userRepository.existsByUsername(newUsername)) {
            newUsername = baseUsername + counter;
            counter++;
        }

        // Create user
        User user = new User();
        user.setUsername(newUsername);
        user.setEmail(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setActive(true);
        
        // Handle admin username linking (only for SALES/SUPPORT, not for ADMIN)
        if (!"ADMIN".equals(roleName)) {
            // ADMIN username is required for SALES/SUPPORT registration
            if (registerRequest.getAdminUsername() == null || registerRequest.getAdminUsername().trim().isEmpty()) {
                throw new RuntimeException("Admin username is required for SALES and SUPPORT registration. Please provide the admin's username.");
            }
            
            // Find admin by username
            User admin = userRepository.findByUsername(registerRequest.getAdminUsername())
                    .orElseThrow(() -> new RuntimeException("Admin not found with username: " + registerRequest.getAdminUsername() + ". Please check the admin username."));
            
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

        // Set audit fields manually to ensure they're set (JPA auditing might not work immediately)
        LocalDateTime now = LocalDateTime.now();
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        
        final String finalRoleName = roleName;
        Role userRole = roleRepository.findByName(roleName)
                .orElseThrow(() -> new RuntimeException("Role not found: " + finalRoleName + ". Please ensure roles are seeded in the database."));
        
        Set<Role> roles = new HashSet<>();
        roles.add(userRole);
        user.setRoles(roles);

        // Save user
        User savedUser = userRepository.save(user);
        
        // Start trial for ADMIN users
        if (savedUser.getRoles() != null && savedUser.getRoles().stream()
                .anyMatch(r -> "ADMIN".equals(r.getName()))) {
            subscriptionService.startTrial(savedUser);
            // Reload to get updated subscription fields
            savedUser = userRepository.findById(savedUser.getId()).orElse(savedUser);
        }

        // Authenticate user
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        registerRequest.getEmail(),
                        registerRequest.getPassword()
                )
        );

        // Generate tokens
        String accessToken = jwtUtil.generateToken(authentication);
        
        // Create refresh token
        RefreshToken refreshToken = createRefreshToken(savedUser);

        // Extract role names
        Set<String> roleNames = roles.stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        // Return response
        return AuthResponse.builder()
                .id(savedUser.getId())
                .username(savedUser.getUsername())
                .email(savedUser.getEmail())
                .token(accessToken)
                .refreshToken(refreshToken.getToken())
                .roles(roleNames)
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest loginRequest) {
        try {
            // First check if user exists and is active
            String email = loginRequest.getEmail();
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new org.springframework.security.authentication.BadCredentialsException("Invalid email or password"));
            
            // Check if user is active
            if (!user.isActive()) {
                throw new org.springframework.security.authentication.DisabledException("Your account has been deactivated. Please contact your administrator.");
            }
            
            // Check subscription status for ADMIN users
            if (!subscriptionService.hasValidSubscription(user)) {
                String message = subscriptionService.getSubscriptionStatusMessage(user);
                throw new org.springframework.security.authentication.DisabledException(
                    message != null ? message : "Your subscription has expired. Please renew to continue using the application.");
            }
            
            // Check if user has a password (OAuth users can't login with password)
            // OAuth users have a temporary password that starts with encoded "TEMP_OAUTH_PASSWORD"
            // We check by trying to match - if password matches the temp pattern, it's an OAuth user
            if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
                throw new org.springframework.security.authentication.BadCredentialsException(
                    "This account was registered using Google OAuth. Please use 'Sign in with Google' to login.");
            }
            // Note: We can't easily check if password is TEMP_OAUTH_PASSWORD without trying to authenticate
            // The authentication will fail if it's a temp password, so we'll catch that below
            
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),
                            loginRequest.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Generate registration code for admins if they don't have one
            if (user.getRoles() != null && user.getRoles().stream().anyMatch(r -> "ADMIN".equals(r.getName()))) {
                if (user.getRegistrationCode() == null || user.getRegistrationCode().trim().isEmpty()) {
                    // Generate unique registration code
                    String code = "ADMIN-" + String.format("%06d", user.getId()) + "-" + 
                            java.util.UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                    user.setRegistrationCode(code);
                    userRepository.save(user);
                }
            }

            // Generate tokens
            String accessToken = jwtUtil.generateToken(authentication);
            
            // Create or update refresh token
            RefreshToken refreshToken = createRefreshToken(user);

            // Extract role names - handle potential null roles
            Set<String> roleNames = new HashSet<>();
            if (user.getRoles() != null) {
                roleNames = user.getRoles().stream()
                        .map(Role::getName)
                        .collect(Collectors.toSet());
            }

            // Return response
            AuthResponse.AuthResponseBuilder responseBuilder = AuthResponse.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .token(accessToken)
                    .refreshToken(refreshToken.getToken())
                    .roles(roleNames);
            
            // Include registration code for ADMIN and SUPER_ADMIN users
            if (user.getRoles() != null && user.getRoles().stream().anyMatch(r -> 
                "ADMIN".equals(r.getName()) || "SUPER_ADMIN".equals(r.getName()))) {
                responseBuilder.registrationCode(user.getRegistrationCode());
            }
            
            // Log successful login
            try {
                auditLogService.logUserLogin(
                    user.getId(),
                    user.getUsername(),
                    getClientIpAddress(),
                    getUserAgent(),
                    getSessionId()
                );
            } catch (Exception e) {
                // Don't let audit logging break login
                org.slf4j.LoggerFactory.getLogger(AuthServiceImpl.class)
                    .warn("Failed to log login audit: {}", e.getMessage());
            }
            
            return responseBuilder.build();
        } catch (org.springframework.security.authentication.DisabledException ex) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED, ex.getMessage());
        } catch (org.springframework.security.authentication.BadCredentialsException ex) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED, ex.getMessage());
        } catch (org.springframework.security.core.AuthenticationException ex) {
            org.slf4j.LoggerFactory.getLogger(AuthServiceImpl.class)
                .warn("Authentication failed for email: {} - {}", loginRequest.getEmail(), ex.getMessage());
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
    }
    
    /**
     * Helper methods to get HTTP request context
     */
    private String getClientIpAddress() {
        try {
            org.springframework.web.context.request.ServletRequestAttributes attributes = 
                (org.springframework.web.context.request.ServletRequestAttributes) 
                    org.springframework.web.context.request.RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                jakarta.servlet.http.HttpServletRequest request = attributes.getRequest();
                String xForwardedFor = request.getHeader("X-Forwarded-For");
                if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
                    return xForwardedFor.split(",")[0].trim();
                }
                String xRealIp = request.getHeader("X-Real-IP");
                if (xRealIp != null && !xRealIp.isEmpty()) {
                    return xRealIp;
                }
                return request.getRemoteAddr();
            }
        } catch (Exception e) {
            // Ignore
        }
        return null;
    }
    
    private String getUserAgent() {
        try {
            org.springframework.web.context.request.ServletRequestAttributes attributes = 
                (org.springframework.web.context.request.ServletRequestAttributes) 
                    org.springframework.web.context.request.RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                return attributes.getRequest().getHeader("User-Agent");
            }
        } catch (Exception e) {
            // Ignore
        }
        return null;
    }
    
    private String getSessionId() {
        try {
            org.springframework.web.context.request.ServletRequestAttributes attributes = 
                (org.springframework.web.context.request.ServletRequestAttributes) 
                    org.springframework.web.context.request.RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                jakarta.servlet.http.HttpSession session = attributes.getRequest().getSession(false);
                return session != null ? session.getId() : null;
            }
        } catch (Exception e) {
            // Ignore
        }
        return null;
    }

    @Override
    public AuthResponse refreshToken(RefreshTokenRequest refreshTokenRequest) {
        String requestRefreshToken = refreshTokenRequest.getRefreshToken();
        
        // Validate refresh token
        if (requestRefreshToken == null || requestRefreshToken.isEmpty()) {
            throw new RuntimeException("Refresh token is required");
        }
        
        // Find refresh token in database
        RefreshToken refreshToken = refreshTokenRepository.findByToken(requestRefreshToken)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));
        
        // Check if token is expired
        if (refreshToken.isExpired()) {
            refreshTokenRepository.delete(refreshToken);
            throw new RuntimeException("Refresh token expired");
        }
        
        // Get user
        User user = refreshToken.getUser();
        
        // Check if user is active
        if (!user.isActive()) {
            throw new RuntimeException("User account is deactivated");
        }
        
        // Extract role names
        Set<String> roleNames = new HashSet<>();
        if (user.getRoles() != null) {
            roleNames = user.getRoles().stream()
                    .map(Role::getName)
                    .collect(Collectors.toSet());
        }
        
        // Generate new access token
        String newAccessToken = jwtUtil.generateToken(user.getEmail(), String.join(",", roleNames));
        
        // Update refresh token
        refreshToken.setExpiryDate(Instant.now().plusSeconds(jwtUtil.getRefreshExpirationMs() / 1000)); // Use configured expiration
        refreshTokenRepository.save(refreshToken);
        
        // Return response with new access token
        return AuthResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .token(newAccessToken)
                .refreshToken(refreshToken.getToken())
                .roles(roleNames)
                .build();
    }

    @Override
    public void logout(String token) {
        // Get user info before clearing context
        User currentUser = null;
        try {
            currentUser = securityService.getCurrentUser();
        } catch (Exception e) {
            // User might not be authenticated
        }
        
        // Clear security context
        SecurityContextHolder.clearContext();
        
        // Log logout
        if (currentUser != null) {
            try {
                auditLogService.logUserLogout(
                    currentUser.getId(),
                    currentUser.getUsername(),
                    getClientIpAddress(),
                    getUserAgent(),
                    getSessionId()
                );
            } catch (Exception e) {
                // Don't let audit logging break logout
                org.slf4j.LoggerFactory.getLogger(AuthServiceImpl.class)
                    .warn("Failed to log logout audit: {}", e.getMessage());
            }
        }
        
        // If token is provided, add it to the blacklist
        if (token != null && token.startsWith("Bearer ")) {
            String jwtToken = token.substring(7);
            
            // Extract expiration date from token
            Date expirationDate = jwtUtil.extractExpiration(jwtToken);
            
            // Create blacklist entry
            TokenBlacklist tokenBlacklist = new TokenBlacklist();
            tokenBlacklist.setToken(jwtToken);
            // Ensure expiry date is set (use current time + 1 hour if extraction fails)
            if (expirationDate != null) {
                tokenBlacklist.setExpiryDate(expirationDate.toInstant());
            } else {
                // Fallback: set expiry to 1 hour from now
                tokenBlacklist.setExpiryDate(java.time.Instant.now().plusSeconds(3600));
            }
            
            // Save to blacklist
            tokenBlacklistRepository.save(tokenBlacklist);
        }
    }
    
    @Override
    public void sendVerificationCode(VerificationCodeRequest request) {
        // NOTE: Verification code is NOT required for registration anymore
        // This endpoint is kept for backward compatibility but registration works without it
        // Verification code is only required for forgot password flow (via sendPasswordResetCode)
        try {
            verificationCodeService.generateAndSendCode(request.getEmail(), "REGISTRATION");
            org.slf4j.LoggerFactory.getLogger(AuthServiceImpl.class)
                .info("Verification code sent successfully to: {}", request.getEmail());
        } catch (Exception e) {
            // Log but don't throw - registration doesn't require verification anymore
            org.slf4j.LoggerFactory.getLogger(AuthServiceImpl.class)
                .warn("Failed to send verification code to email: {}. Error: {}. " +
                    "Note: Verification code is not required for registration - registration can proceed without it.", 
                    request.getEmail(), e.getMessage());
            // Return success even if email fails - registration doesn't need verification
            // This allows registration to work even when email server is not configured
        }
    }
    
    @Override
    public boolean verifyCode(VerifyCodeRequest request) {
        // NOTE: Verification code is NOT required for registration anymore
        // This method is kept for backward compatibility
        // For registration, this will always return true (verification not enforced)
        try {
            return verificationCodeService.verifyCode(request.getEmail(), request.getCode(), "REGISTRATION");
        } catch (Exception e) {
            // If verification fails, return true anyway - registration doesn't require verification
            org.slf4j.LoggerFactory.getLogger(AuthServiceImpl.class)
                .warn("Verification code check failed for email: {}. " +
                    "Note: Verification code is not required for registration.", request.getEmail());
            return true; // Allow registration to proceed
        }
    }
    
    @Override
    public void sendPasswordResetCode(VerificationCodeRequest request) {
        // Check if email is registered
        if (!userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email was not registered");
        }
        
        try {
            // Generate and send code
            verificationCodeService.generateAndSendCode(request.getEmail(), "PASSWORD_RESET");
            // If we get here, code was generated successfully
        } catch (RuntimeException e) {
            // Re-throw RuntimeException (like validation errors or email not registered)
            throw e;
        } catch (Exception e) {
            // Log the error
            org.slf4j.LoggerFactory.getLogger(AuthServiceImpl.class)
                .error("Error in password reset code generation: {}", e.getMessage(), e);
            // Throw a user-friendly error
            throw new RuntimeException("Failed to send password reset code. Please try again later.", e);
        }
    }
    
    @Override
    public boolean verifyPasswordResetCode(VerifyCodeRequest request) {
        return verificationCodeService.verifyCode(request.getEmail(), request.getCode(), "PASSWORD_RESET");
    }
    
    @Override
    public void resetPassword(ResetPasswordRequest request) {
        try {
            // Verify code first
            if (!verificationCodeService.verifyCode(request.getEmail(), request.getCode(), "PASSWORD_RESET")) {
                throw new RuntimeException("Invalid or expired verification code.");
            }
            
            // Find user
            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new RuntimeException("User not found with email: " + request.getEmail()));
            
            // Update password
            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
            userRepository.save(user);
            
            // Send confirmation email (don't fail if email sending fails)
            try {
                emailService.sendSimpleMessage(
                    request.getEmail(),
                    "Password Reset Successful",
                    "Your password has been successfully reset. If you did not perform this action, please contact support immediately."
                );
            } catch (Exception e) {
                // Log but don't fail - password is already reset
                System.err.println("Failed to send password reset confirmation email: " + e.getMessage());
            }
        } catch (RuntimeException e) {
            // Re-throw RuntimeException (like invalid code or user not found)
            throw e;
        } catch (Exception e) {
            // Log the error
            System.err.println("Error resetting password: " + e.getMessage());
            e.printStackTrace();
            // Throw a user-friendly error
            throw new RuntimeException("Failed to reset password. Please try again later.", e);
        }
    }
    
    private RefreshToken createRefreshToken(User user) {
        // Delete existing refresh token for user
        refreshTokenRepository.findByUser(user).ifPresent(refreshTokenRepository::delete);
        
        // Create new refresh token
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setExpiryDate(Instant.now().plusSeconds(jwtUtil.getRefreshExpirationMs() / 1000)); // Use configured expiration
        
        return refreshTokenRepository.save(refreshToken);
    }
}