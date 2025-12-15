package com.offket.gateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

@Component
public class JwtAuthenticationFilter extends AbstractGatewayFilterFactory<JwtAuthenticationFilter.Config> {

    @Value("${jwt.secret:mySecretKey}")
    private String secret;

    private SecretKey getSigningKey() {
        return new SecretKeySpec(secret.getBytes(), "HmacSHA256");
    }

    public JwtAuthenticationFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            String path = exchange.getRequest().getPath().toString();
            
            // Skip authentication for auth endpoints
            if (path.startsWith("/api/auth")) {
                return chain.filter(exchange);
            }
            
            // Skip authentication for public endpoints
            if (path.startsWith("/api/public")) {
                return chain.filter(exchange);
            }

            List<String> authHeaders = exchange.getRequest().getHeaders().get(HttpHeaders.AUTHORIZATION);
            
            if (authHeaders == null || authHeaders.isEmpty()) {
                return onError(exchange, "Missing authorization header", HttpStatus.UNAUTHORIZED);
            }
            
            String authHeader = authHeaders.get(0);
            
            if (!authHeader.startsWith("Bearer ")) {
                return onError(exchange, "Invalid authorization header", HttpStatus.UNAUTHORIZED);
            }
            
            String token = authHeader.substring(7);
            
            try {
                Claims claims = Jwts.parserBuilder()
                        .setSigningKey(getSigningKey())
                        .build()
                        .parseClaimsJws(token)
                        .getBody();
                
                // Extract user roles
                String roleClaim = (String) claims.get("role");
                List<String> roles = new ArrayList<>();
                
                if (roleClaim != null) {
                    if (roleClaim.contains(",")) {
                        roles.addAll(Arrays.asList(roleClaim.split(",")));
                    } else {
                        roles.add(roleClaim);
                    }
                }
                
                // Check role-based access for specific paths
                if (path.startsWith("/api/users") && !roles.contains("ADMIN")) {
                    return onError(exchange, "Access denied: Admin role required", HttpStatus.FORBIDDEN);
                }
                
                if (path.startsWith("/api/reports") && !roles.contains("ADMIN")) {
                    return onError(exchange, "Access denied: Admin role required", HttpStatus.FORBIDDEN);
                }
                
                if (path.startsWith("/api/audit-logs") && !roles.contains("ADMIN")) {
                    return onError(exchange, "Access denied: Admin role required", HttpStatus.FORBIDDEN);
                }
                
                // Add user details to request headers
                ServerWebExchange mutatedExchange = exchange.mutate()
                        .request(exchange.getRequest().mutate()
                                .header("X-User-ID", claims.getSubject())
                                .header("X-User-Roles", String.join(",", roles))
                                .build())
                        .build();
                
                return chain.filter(mutatedExchange);
            } catch (Exception e) {
                return onError(exchange, "Invalid JWT token", HttpStatus.UNAUTHORIZED);
            }
        };
    }

    public static class Config {
        // Configuration properties if needed
    }

    private Mono<Void> onError(ServerWebExchange exchange, String err, HttpStatus httpStatus) {
        exchange.getResponse().setStatusCode(httpStatus);
        return exchange.getResponse().setComplete();
    }
}