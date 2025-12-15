package com.offket.crm.config; // keep this package or adjust to match your project's package structure

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Logs the request body for POST /api/auth/login without consuming the input stream.
 * Uses ContentCachingRequestWrapper to buffer the request so controller can read the body normally.
 *
 * Safe for debugging: does not alter request/response or interfere with controller processing.
 */
@Component
public class LoginRequestLoggingFilter implements Filter {

    @Override
    public void doFilter(jakarta.servlet.ServletRequest servletRequest,
                         jakarta.servlet.ServletResponse servletResponse,
                         FilterChain filterChain) throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        final String path = request.getRequestURI();
        final String method = request.getMethod();

        if ("/api/auth/login".equalsIgnoreCase(path) && "POST".equalsIgnoreCase(method)) {
            // Wrap the request so the body is cached and still readable by the controller
            ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request);
            try {
                // Proceed down the filter chain -> controller reads the body as usual
                filterChain.doFilter(wrappedRequest, response);
            } finally {
                // After controller & filters have executed, read the cached body
                byte[] buf = wrappedRequest.getContentAsByteArray();
                if (buf.length > 0) {
                    String payload = new String(buf, StandardCharsets.UTF_8);
                    System.out.println("=== [LoginRequestLoggingFilter] /api/auth/login payload ===");
                    System.out.println(payload);
                    System.out.println("=== [End payload] ===");
                } else {
                    System.out.println("=== [LoginRequestLoggingFilter] No payload in /api/auth/login request ===");
                }
            }
        } else {
            // Not the login endpoint — pass through quickly
            filterChain.doFilter(servletRequest, servletResponse);
        }
    }
}
