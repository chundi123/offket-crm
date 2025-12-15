package com.offket.crm.serviceimpl;

import com.offket.crm.model.User;
import com.offket.crm.repository.UserRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.stream.Collectors;
import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        // Handle potential null roles
        List<SimpleGrantedAuthority> authorities = Collections.emptyList();
        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            authorities = user.getRoles().stream()
                .map(role -> {
                    String roleName = role.getName();
                    // Ensure role name is uppercase and has ROLE_ prefix
                    String authority = "ROLE_" + roleName.toUpperCase();
                    return new SimpleGrantedAuthority(authority);
                })
                .collect(Collectors.toList());
        } else {
            // Log warning if user has no roles
            org.slf4j.LoggerFactory.getLogger(CustomUserDetailsService.class)
                .warn("User '{}' has no roles assigned!", email);
        }

        // Handle OAuth users who don't have passwords
        String password = user.getPassword();
        if (password == null || password.isEmpty()) {
            // OAuth users - use a placeholder password that will never be checked
            password = "{noop}oauth_user";
        }
        
        UserDetails userDetails = org.springframework.security.core.userdetails.User
            .withUsername(user.getEmail())
            .password(password)
            .authorities(authorities)
            .disabled(!user.isActive()) // Disable if user is not active
            .build();
            
        // Log for debugging
        org.slf4j.LoggerFactory.getLogger(CustomUserDetailsService.class)
            .info("Loaded user '{}' with authorities: {}", email, authorities);
            
        return userDetails;
    }
}