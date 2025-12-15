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

    public AuthServiceImpl(UserRepository userRepository,
                          RoleRepository roleRepository,
                          RefreshTokenRepository refreshTokenRepository,
                          TokenBlacklistRepository tokenBlacklistRepository,
                          PasswordEncoder passwordEncoder,
                          AuthenticationManager authenticationManager,
                          JwtUtil jwtUtil,
                          VerificationCodeService verificationCodeService,
                          EmailService emailService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.tokenBlacklistRepository = tokenBlacklistRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.verificationCodeService = verificationCodeService;
        this.emailService = emailService;
    }

    @Override
    public AuthResponse register(RegisterRequest registerRequest) {
        // Check if email already exists
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new RuntimeException("This email is already registered. Please use a different email or sign in.");
        }
        
        // Check if username already exists
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new RuntimeException("This username is already taken. Please choose a different username.");
        }

        // Create user
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setEmail(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setActive(true);

        // Set audit fields manually to ensure they're set (JPA auditing might not work immediately)
        LocalDateTime now = LocalDateTime.now();
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        // Set role - default to SALE if not provided or invalid
        String roleName = "SALE";
        if (registerRequest.getRole() != null && !registerRequest.getRole().isEmpty()) {
            roleName = registerRequest.getRole().toUpperCase();
        }
        
        // Validate role name
        if (!("ADMIN".equals(roleName) || "SALE".equals(roleName) || "SUPPORT".equals(roleName))) {
            roleName = "SALE"; // Default to SALE if invalid role
        }
        
        final String finalRoleName = roleName;
        Role userRole = roleRepository.findByName(roleName)
                .orElseThrow(() -> new RuntimeException("Role not found: " + finalRoleName + ". Please ensure roles are seeded in the database."));
        
        Set<Role> roles = new HashSet<>();
        roles.add(userRole);
        user.setRoles(roles);

        // Save user
        User savedUser = userRepository.save(user);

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
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),
                            loginRequest.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Get user details
            String email = loginRequest.getEmail();
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new org.springframework.security.authentication.BadCredentialsException("Invalid credentials"));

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
            return AuthResponse.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .token(accessToken)
                    .refreshToken(refreshToken.getToken())
                    .roles(roleNames)
                    .build();
        } catch (org.springframework.security.core.AuthenticationException ex) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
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
        // Clear security context
        SecurityContextHolder.clearContext();
        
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
        try {
            // Check if email already exists
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new RuntimeException("This email is already registered. Please use a different email or sign in.");
            }
            
            verificationCodeService.generateAndSendCode(request.getEmail(), "REGISTRATION");
        } catch (RuntimeException e) {
            // Re-throw RuntimeException (like email already exists)
            throw e;
        } catch (Exception e) {
            // Log the error
            System.err.println("Error sending verification code: " + e.getMessage());
            e.printStackTrace();
            // Throw a user-friendly error
            throw new RuntimeException("Failed to send verification code. Please try again later.", e);
        }
    }
    
    @Override
    public boolean verifyCode(VerifyCodeRequest request) {
        return verificationCodeService.verifyCode(request.getEmail(), request.getCode(), "REGISTRATION");
    }
    
    @Override
    public void sendPasswordResetCode(VerificationCodeRequest request) {
        try {
            // Always generate and send code (even if email doesn't exist) to prevent email enumeration
            // This is a security best practice - don't reveal which emails are registered
            verificationCodeService.generateAndSendCode(request.getEmail(), "PASSWORD_RESET");
            // If we get here, code was generated successfully (email sending might have failed but code is stored)
        } catch (RuntimeException e) {
            // Re-throw RuntimeException (like validation errors)
            throw e;
        } catch (Exception e) {
            // Log the error but don't fail - code might still be generated
            System.err.println("Error in password reset code generation: " + e.getMessage());
            e.printStackTrace();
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