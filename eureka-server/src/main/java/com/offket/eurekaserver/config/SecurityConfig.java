package com.offket.eurekaserver.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // For development: Allow all access to Eureka dashboard
        // For production: Enable authentication
        http
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/eureka/**")
                        .ignoringRequestMatchers("/actuator/**")
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/eureka/**").permitAll()
                        .requestMatchers("/actuator/**").permitAll()
                        .anyRequest().permitAll() // Change to authenticated() in production
                );
        return http.build();
    }
}

