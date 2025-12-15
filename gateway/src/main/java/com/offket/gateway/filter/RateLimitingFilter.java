package com.offket.gateway.filter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * FALLBACK: In-memory rate limiting (used when Redis is not available)
 * 
 * NOTE: For production with multiple gateway instances, use RedisRateLimitingFilter instead
 * This filter is kept as a fallback for development/testing
 */
@Component
@ConditionalOnProperty(name = "spring.redis.host", havingValue = "", matchIfMissing = true)
public class RateLimitingFilter extends AbstractGatewayFilterFactory<RateLimitingFilter.Config> {
    
    // Simple in-memory rate limiter (in production, use Redis or similar)
    private final Map<String, AtomicInteger> requestCounts = new ConcurrentHashMap<>();
    private final Map<String, Long> windowStartTimes = new ConcurrentHashMap<>();
    
    @Value("${rate.limit.window:60000}") // 60 seconds default
    private long windowSize;
    
    @Value("${rate.limit.requests:100}") // 100 requests per window default
    private int maxRequests;

    public RateLimitingFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            String clientId = getClientId(exchange);
            long currentTime = System.currentTimeMillis();
            
            // Clean up old entries
            cleanupExpiredEntries(currentTime);
            
            // Get or create counter for this client
            AtomicInteger counter = requestCounts.computeIfAbsent(clientId, k -> new AtomicInteger(0));
            windowStartTimes.putIfAbsent(clientId, currentTime);
            
            // Check if we're within the rate limit
            if (counter.incrementAndGet() > maxRequests) {
                return onError(exchange, "Rate limit exceeded", HttpStatus.TOO_MANY_REQUESTS);
            }
            
            return chain.filter(exchange);
        };
    }

    private String getClientId(ServerWebExchange exchange) {
        // In a real implementation, you might use API keys or more sophisticated client identification
        String ip = exchange.getRequest().getRemoteAddress() != null ? 
            exchange.getRequest().getRemoteAddress().getAddress().getHostAddress() : "unknown";
        return ip;
    }
    
    private void cleanupExpiredEntries(long currentTime) {
        windowStartTimes.entrySet().removeIf(entry -> {
            if (currentTime - entry.getValue() > windowSize) {
                requestCounts.remove(entry.getKey());
                return true;
            }
            return false;
        });
    }

    public static class Config {
        // Configuration properties if needed
    }

    private Mono<Void> onError(ServerWebExchange exchange, String err, HttpStatus httpStatus) {
        exchange.getResponse().setStatusCode(httpStatus);
        return exchange.getResponse().setComplete();
    }
}