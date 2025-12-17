package com.offket.crm.util;

import com.offket.crm.serviceimpl.CustomUserDetailsService;
import com.offket.crm.repository.TokenBlacklistRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.lang.NonNull;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT filter: validates token, loads UserDetails and sets Authentication in SecurityContext.
 * IMPORTANT: Uses the authorities from UserDetails to avoid mismatches between token claims and DB authorities.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;
    private final TokenBlacklistRepository tokenBlacklistRepository;

    public JwtAuthenticationFilter(JwtUtil jwtUtil, 
                                  CustomUserDetailsService userDetailsService,
                                  TokenBlacklistRepository tokenBlacklistRepository) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
        this.tokenBlacklistRepository = tokenBlacklistRepository;
    }

    private boolean isPublicPath(String path) {
        return path.startsWith("/api/auth")
                || path.startsWith("/v3/api-docs")
                || path.startsWith("/swagger")
                || path.startsWith("/swagger-ui")
                || path.startsWith("/actuator");
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        // allow public endpoints and preflight requests
        if (isPublicPath(path) || "OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");
        String token = null;
        String username = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7).trim();
            try {
                // Check if token is blacklisted
                if (tokenBlacklistRepository.findByToken(token).isPresent()) {
                    log.debug("Token is blacklisted");
                    filterChain.doFilter(request, response);
                    return;
                }
                
                username = jwtUtil.extractUsername(token);
            } catch (Exception e) {
                log.debug("Failed to extract username from token: {}", e.getMessage());
            }
        }

        try {
            if (token != null && username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // load user details from DB (this gives us the canonical authorities)
                try {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                    if (jwtUtil.validateToken(token, userDetails)) {
                        // Use authorities from userDetails (safer than constructing from token claim)
                        UsernamePasswordAuthenticationToken authToken =
                                new UsernamePasswordAuthenticationToken(
                                        userDetails,
                                        null,
                                        userDetails.getAuthorities()
                                );

                        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authToken);

                        // Debug log to help diagnose authorization issues
                        log.info("Authenticated user '{}' with authorities={}", username, userDetails.getAuthorities());
                    } else {
                        log.warn("Token validation failed for user: {}", username);
                    }
                } catch (org.springframework.security.core.userdetails.UsernameNotFoundException e) {
                    // User not found - token might be for a deleted user
                    // Clear the token and let the request continue (will be rejected as unauthenticated)
                    log.warn("User '{}' from token not found in database. Token may be invalid or user was deleted.", username);
                    // Don't set authentication - request will be treated as unauthenticated
                }
            } else if (token != null && username != null) {
                // Authentication already exists, log it for debugging
                Authentication existingAuth = SecurityContextHolder.getContext().getAuthentication();
                log.debug("Authentication already exists for user '{}' with authorities={}", username, existingAuth != null ? existingAuth.getAuthorities() : "null");
            }
        } catch (Exception ex) {
            // Do not block the chain; downstream will return 401/403 if unauthenticated/unauthorized
            log.error("JWT processing failed for path {}: {}", path, ex.getMessage(), ex);
        }

        filterChain.doFilter(request, response);
    }
}