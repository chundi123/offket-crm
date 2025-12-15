package com.offket.authservice.service.impl;

import com.offket.authservice.dto.AuthResponse;
import com.offket.authservice.dto.LoginRequest;
import com.offket.authservice.dto.LogoutRequest;
import com.offket.authservice.dto.RefreshTokenRequest;
import com.offket.authservice.dto.RegisterRequest;
import com.offket.authservice.exception.BadRequestException;
import com.offket.authservice.exception.ResourceNotFoundException;
import com.offket.authservice.exception.UnauthorizedException;
import com.offket.authservice.model.RefreshToken;
import com.offket.authservice.model.Role;
import com.offket.authservice.model.TokenBlacklist;
import com.offket.authservice.model.User;
import com.offket.authservice.repository.RefreshTokenRepository;
import com.offket.authservice.repository.RoleRepository;
import com.offket.authservice.repository.TokenBlacklistRepository;
import com.offket.authservice.repository.UserRepository;
import com.offket.authservice.security.JwtUtil;
import com.offket.authservice.service.AuthService;
import jakarta.transaction.Transactional;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenBlacklistRepository tokenBlacklistRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username already registered");
        }

        Set<Role> roles = resolveRoles(request.getRoles());
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .active(true)
                .roles(roles)
                .build();
        userRepository.save(user);

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(authentication);

        return buildAuthResponse(user, authentication);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            if (!user.isActive()) {
                throw new UnauthorizedException("User account is deactivated");
            }
            SecurityContextHolder.getContext().setAuthentication(authentication);
            return buildAuthResponse(user, authentication);
        } catch (BadCredentialsException ex) {
            throw new BadRequestException("Invalid email or password");
        }
    }

    @Override
    public AuthResponse refresh(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        if (refreshToken.isExpired()) {
            refreshTokenRepository.delete(refreshToken);
            throw new UnauthorizedException("Refresh token expired");
        }

        User user = refreshToken.getUser();
        if (!user.isActive()) {
            throw new UnauthorizedException("User account is deactivated");
        }

        Set<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());
        String accessToken = jwtUtil.generateAccessToken(user.getEmail(), roles);

        refreshToken.setExpiresAt(Instant.now().plusMillis(jwtUtil.getRefreshTokenValidityMs()));
        refreshTokenRepository.save(refreshToken);

        return AuthResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .accessTokenExpiresIn(jwtUtil.getAccessTokenValidityMs())
                .refreshTokenExpiresIn(jwtUtil.getRefreshTokenValidityMs())
                .roles(roles)
                .tokenType("Bearer")
                .build();
    }

    @Override
    @Transactional
    public void logout(LogoutRequest request) {
        String token = sanitizeBearer(request.getAccessToken());
        if (token != null) {
            tokenBlacklistRepository.save(TokenBlacklist.builder()
                    .token(token)
                    .expiresAt(jwtUtil.extractExpiration(token).toInstant())
                    .build());
        }
        if (request.getRefreshToken() != null && !request.getRefreshToken().isBlank()) {
            refreshTokenRepository.findByToken(request.getRefreshToken())
                    .ifPresent(refreshTokenRepository::delete);
        }
        SecurityContextHolder.clearContext();
    }

    private AuthResponse buildAuthResponse(User user, Authentication authentication) {
        String accessToken = jwtUtil.generateAccessToken(authentication);
        RefreshToken refreshToken = rotateRefreshToken(user);
        Set<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        return AuthResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .accessTokenExpiresIn(jwtUtil.getAccessTokenValidityMs())
                .refreshTokenExpiresIn(jwtUtil.getRefreshTokenValidityMs())
                .roles(roles)
                .tokenType("Bearer")
                .build();
    }

    private RefreshToken rotateRefreshToken(User user) {
        refreshTokenRepository.deleteByUser(user);
        RefreshToken token = RefreshToken.builder()
                .user(user)
                .token(UUID.randomUUID().toString())
                .expiresAt(Instant.now().plusMillis(jwtUtil.getRefreshTokenValidityMs()))
                .build();
        return refreshTokenRepository.save(token);
    }

    private Set<Role> resolveRoles(Set<String> roleNames) {
        Set<String> requested = (roleNames == null || roleNames.isEmpty())
                ? Set.of("USER")
                : roleNames.stream().map(String::toUpperCase).collect(Collectors.toSet());
        Set<Role> roles = new HashSet<>();
        for (String name : requested) {
            Role role = roleRepository.findByName(name)
                    .orElseThrow(() -> new BadRequestException("Role not found: " + name));
            roles.add(role);
        }
        return roles;
    }

    private String sanitizeBearer(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        if (token.startsWith("Bearer ")) {
            return token.substring(7).trim();
        }
        return token.trim();
    }
}

