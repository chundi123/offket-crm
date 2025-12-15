package com.offket.crm.config; // keep this package or adjust to match your project's package structure

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

/**
 * Temporary debugging exception handler.
 * - Prints stacktraces to the server console
 * - Returns a concise JSON error payload to the client
 *
 * IMPORTANT: Keep this only for debugging. Remove or tighten before production.
 */
@ControllerAdvice
public class DebugExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleAll(Exception ex) {
        // Print full stacktrace to console (so you can paste it)
        ex.printStackTrace();

        Map<String, Object> body = new HashMap<>();
        body.put("error", ex.getClass().getSimpleName());
        body.put("message", ex.getMessage());
        body.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.status(500).body(body);
    }
}
