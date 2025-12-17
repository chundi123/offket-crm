package com.offket.crm.config;

import com.offket.crm.filter.AuthenticationAuditFilter;
import com.offket.crm.filter.SubscriptionFilter;
import com.offket.crm.serviceimpl.CustomUserDetailsService;
import com.offket.crm.util.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.http.HttpMethod;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import java.util.Arrays;
import java.util.List;

/**
 * Improved Security configuration:
 *  - constructor injection (safer / testable)
 *  - explicit permit for auth, swagger/openapi & actuator
 *  - CORS allows localhost:3000 and can be adjusted per env
 *  - stateless session, JWT filter registered before UsernamePasswordAuthenticationFilter
 *  - AuthenticationProvider wired with PasswordEncoder and CustomUserDetailsService
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final AuthenticationAuditFilter authenticationAuditFilter;
    private final SubscriptionFilter subscriptionFilter;
    private final CustomUserDetailsService userDetailsService;
    private final OAuth2SuccessHandler oauth2SuccessHandler;
    private final OAuth2FailureHandler oauth2FailureHandler;
    private final Environment environment;
    
    @Value("${frontend.url:http://localhost:3000}")
    private String frontendUrl;
    
    @Value("${cors.allowed.origins:}")
    private String allowedOriginsConfig;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
                          AuthenticationAuditFilter authenticationAuditFilter,
                          SubscriptionFilter subscriptionFilter,
                          CustomUserDetailsService userDetailsService,
                          OAuth2SuccessHandler oauth2SuccessHandler,
                          OAuth2FailureHandler oauth2FailureHandler,
                          Environment environment) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.authenticationAuditFilter = authenticationAuditFilter;
        this.subscriptionFilter = subscriptionFilter;
        this.userDetailsService = userDetailsService;
        this.oauth2SuccessHandler = oauth2SuccessHandler;
        this.oauth2FailureHandler = oauth2FailureHandler;
        this.environment = environment;
    }
    
    private boolean isProduction() {
        return Arrays.asList(environment.getActiveProfiles()).contains("prod");
    }

    @Bean
    @SuppressWarnings("deprecation")
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // PRODUCTION: Enable CSRF protection (disabled in dev for easier testing)
        if (isProduction()) {
            http.csrf(csrf -> csrf
                .csrfTokenRepository(org.springframework.security.web.csrf.CookieCsrfTokenRepository.withHttpOnlyFalse())
                .ignoringRequestMatchers("/api/auth/**", "/actuator/health") // Allow auth endpoints
            );
        } else {
            http.csrf(csrf -> csrf.disable()); // Disable in dev
        }
        
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource())) // ✅ use explicit CORS configuration
            .authorizeHttpRequests(auth -> auth
                // ✅ allow preflight requests
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                
                // PHONEPE WEBHOOKS - Must be public for PhonePe to send notifications
                .requestMatchers("/api/webhooks/phonepe/**").permitAll()

                // STATIC RESOURCES
                .requestMatchers("/favicon.ico", "/error", "/robots.txt").permitAll()

                // PUBLIC
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/public/**").permitAll()
                .requestMatchers("/oauth2/**", "/login/oauth2/**").permitAll()

                // SWAGGER - Restrict in production to admin only, allow in dev
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html")
                    .access((authentication, object) -> {
                        if (isProduction()) {
                            // Production: Only allow admins
                            org.springframework.security.core.Authentication authObj = authentication.get();
                            if (authObj != null && authObj.getAuthorities().stream()
                                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || 
                                              a.getAuthority().equals("ROLE_SUPER_ADMIN"))) {
                                return new org.springframework.security.authorization.AuthorizationDecision(true);
                            }
                            return new org.springframework.security.authorization.AuthorizationDecision(false);
                        } else {
                            // Development: Allow all
                            return new org.springframework.security.authorization.AuthorizationDecision(true);
                        }
                    })

                // ACTUATOR - CRITICAL FIX: Restrict to authenticated admin users only
                // Expose health endpoint publicly for orchestration, but restrict others
                .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                .requestMatchers("/actuator/**").hasAnyRole("ADMIN", "SUPER_ADMIN")

                // ADMIN ONLY (SUPER_ADMIN also has access)
                .requestMatchers("/api/users/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                .requestMatchers("/api/reports/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                .requestMatchers("/api/settings/**").hasAnyRole("ADMIN", "SUPER_ADMIN")

                // SALES AREA
                .requestMatchers("/api/sales/**").hasAnyRole("ADMIN", "SUPER_ADMIN", "SALES", "SALE")

                // SUPPORT AREA
                .requestMatchers("/api/support/**").hasAnyRole("ADMIN", "SUPER_ADMIN", "SUPPORT")
                .requestMatchers("/api/notifications/**").hasAnyRole("ADMIN", "SUPER_ADMIN", "SALES", "SALE", "SUPPORT")
                .requestMatchers("/api/audit-logs/**").hasAnyRole("ADMIN", "SUPER_ADMIN")

                .anyRequest().authenticated()
            )
            .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authenticationProvider(authenticationProvider())
            .oauth2Login(oauth2 -> oauth2
                .successHandler(oauth2SuccessHandler)
                .failureHandler(oauth2FailureHandler)
            )
            .addFilterBefore(authenticationAuditFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterAfter(subscriptionFilter, JwtAuthenticationFilter.class);

        return http.build();
    }



    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * CORS configuration - Production-aware
     * In production: Only allows configured origins from CORS_ALLOWED_ORIGINS env var
     * In development: Allows localhost for easier development
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        if (isProduction()) {
            // PRODUCTION: Strict CORS - only allow configured origins
            if (allowedOriginsConfig != null && !allowedOriginsConfig.isEmpty()) {
                List<String> allowedOrigins = Arrays.asList(allowedOriginsConfig.split(","));
                configuration.setAllowedOrigins(allowedOrigins);
            } else {
                // Fallback: Use frontend URL if no explicit CORS config
                configuration.setAllowedOrigins(Arrays.asList(frontendUrl));
            }
        } else {
            // DEVELOPMENT: Allow localhost for development
            configuration.setAllowedOriginPatterns(Arrays.asList(
                "http://localhost:*", 
                "http://127.0.0.1:*"
            ));
        }
        
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS", "HEAD"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        configuration.setExposedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Total-Count"));
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
    
    /**
     * Additional WebMvcConfigurer for CORS (backup)
     * Only used in development - production uses CorsConfigurationSource
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(@NonNull CorsRegistry registry) {
                if (!isProduction()) {
                    // Only configure in development
                    registry.addMapping("/**")
                            .allowedOrigins("http://localhost:3000", "http://localhost:3001", "http://localhost:5173", "http://127.0.0.1:3000", "http://127.0.0.1:5173")
                            .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                            .allowedHeaders("*")
                            .allowCredentials(true)
                            .maxAge(3600);
                }
            }
        };
    }
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}