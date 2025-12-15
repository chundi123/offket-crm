package com.offket.crm.exception;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Validation errors: @Valid, @NotBlank, @Email
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex, WebRequest request) {
        StringBuilder errorMessage = new StringBuilder();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errorMessage.append(error.getField()).append(": ").append(error.getDefaultMessage()).append("; "));
        
        ApiErrorResponse errorResponse = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .message(errorMessage.toString())
                .path(request.getDescription(false).substring(4)) // Remove "uri=" prefix
                .build();

        return ResponseEntity.badRequest().body(errorResponse);
    }

    // Wrong parameters: invalid ENUM / type mismatch
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex, WebRequest request) {
        ApiErrorResponse errorResponse = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .message("Invalid value: " + ex.getValue())
                .path(request.getDescription(false).substring(4)) // Remove "uri=" prefix
                .build();

        return ResponseEntity.badRequest().body(errorResponse);
    }

    // JSON deserialization errors (e.g., date format, type mismatch)
    @ExceptionHandler(org.springframework.http.converter.HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleHttpMessageNotReadable(org.springframework.http.converter.HttpMessageNotReadableException ex, WebRequest request) {
        String message = "Invalid request body format";
        
        // Extract more specific error information
        Throwable cause = ex.getCause();
        if (cause instanceof com.fasterxml.jackson.databind.exc.InvalidFormatException) {
            com.fasterxml.jackson.databind.exc.InvalidFormatException formatEx = (com.fasterxml.jackson.databind.exc.InvalidFormatException) cause;
            String field = formatEx.getPath().stream()
                    .map(ref -> ref.getFieldName())
                    .reduce((first, second) -> second)
                    .orElse("unknown");
            
            if (formatEx.getTargetType() != null && formatEx.getTargetType().getName().contains("LocalDateTime")) {
                message = String.format("Invalid date format for field '%s'. Expected format: 'YYYY-MM-DD' or 'YYYY-MM-DDTHH:mm:ss'", field);
            } else {
                message = String.format("Invalid format for field '%s'. Expected type: %s", field, formatEx.getTargetType() != null ? formatEx.getTargetType().getSimpleName() : "unknown");
            }
        } else if (cause instanceof com.fasterxml.jackson.databind.exc.MismatchedInputException) {
            com.fasterxml.jackson.databind.exc.MismatchedInputException mismatchEx = (com.fasterxml.jackson.databind.exc.MismatchedInputException) cause;
            String field = mismatchEx.getPath().stream()
                    .map(ref -> ref.getFieldName() != null ? ref.getFieldName() : "")
                    .filter(name -> !name.isEmpty())
                    .findFirst()
                    .orElse("unknown");
            String expectedType = mismatchEx.getTargetType() != null ? mismatchEx.getTargetType().getSimpleName() : "unknown";
            if (expectedType.equals("String") && mismatchEx.getMessage() != null && mismatchEx.getMessage().contains("Object value")) {
                message = String.format("Field '%s' should be a string value, but received an object. Please check your request format.", field);
            } else {
                message = String.format("Invalid data type for field '%s'. Expected: %s, but received an incompatible type.", field, expectedType);
            }
        } else if (cause != null) {
            message = "Invalid request body: " + cause.getMessage();
        }
        
        ApiErrorResponse errorResponse = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .message(message)
                .path(request.getDescription(false).substring(4))
                .build();

        return ResponseEntity.badRequest().body(errorResponse);
    }

    // Custom 404: ResourceNotFoundException
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(ResourceNotFoundException ex, WebRequest request) {
        ApiErrorResponse errorResponse = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.NOT_FOUND.value())
                .error(HttpStatus.NOT_FOUND.getReasonPhrase())
                .message(ex.getMessage())
                .path(request.getDescription(false).substring(4)) // Remove "uri=" prefix
                .build();

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    // Custom 404: UserNotFoundException
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleUserNotFound(UserNotFoundException ex, WebRequest request) {
        ApiErrorResponse errorResponse = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.NOT_FOUND.value())
                .error(HttpStatus.NOT_FOUND.getReasonPhrase())
                .message(ex.getMessage())
                .path(request.getDescription(false).substring(4)) // Remove "uri=" prefix
                .build();

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    // Custom 409: UserConflictException
    @ExceptionHandler(UserConflictException.class)
    public ResponseEntity<ApiErrorResponse> handleUserConflict(UserConflictException ex, WebRequest request) {
        ApiErrorResponse errorResponse = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.CONFLICT.value())
                .error(HttpStatus.CONFLICT.getReasonPhrase())
                .message(ex.getMessage())
                .path(request.getDescription(false).substring(4)) // Remove "uri=" prefix
                .build();

        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    // JWT Expired Token Exception
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<ApiErrorResponse> handleExpiredJwt(ExpiredJwtException ex, WebRequest request) {
        ApiErrorResponse errorResponse = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.UNAUTHORIZED.value())
                .error(HttpStatus.UNAUTHORIZED.getReasonPhrase())
                .message("JWT token has expired")
                .path(request.getDescription(false).substring(4)) // Remove "uri=" prefix
                .build();

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }

    // JWT Generic Exception
    @ExceptionHandler(JwtException.class)
    public ResponseEntity<ApiErrorResponse> handleJwtException(JwtException ex, WebRequest request) {
        ApiErrorResponse errorResponse = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.UNAUTHORIZED.value())
                .error(HttpStatus.UNAUTHORIZED.getReasonPhrase())
                .message("Invalid JWT token")
                .path(request.getDescription(false).substring(4)) // Remove "uri=" prefix
                .build();

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }

    // Authentication exceptions
    @ExceptionHandler(org.springframework.security.authentication.BadCredentialsException.class)
    public ResponseEntity<ApiErrorResponse> handleBadCredentials(org.springframework.security.authentication.BadCredentialsException ex, WebRequest request) {
        ApiErrorResponse errorResponse = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.UNAUTHORIZED.value())
                .error(HttpStatus.UNAUTHORIZED.getReasonPhrase())
                .message("Invalid email or password")
                .path(request.getDescription(false).substring(4))
                .build();

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }

    @ExceptionHandler(org.springframework.security.core.AuthenticationException.class)
    public ResponseEntity<ApiErrorResponse> handleAuthentication(org.springframework.security.core.AuthenticationException ex, WebRequest request) {
        ApiErrorResponse errorResponse = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.UNAUTHORIZED.value())
                .error(HttpStatus.UNAUTHORIZED.getReasonPhrase())
                .message("Authentication failed: " + ex.getMessage())
                .path(request.getDescription(false).substring(4))
                .build();

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }

    // Access Denied Exception (403 Forbidden)
    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDenied(org.springframework.security.access.AccessDeniedException ex, WebRequest request) {
        ApiErrorResponse errorResponse = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.FORBIDDEN.value())
                .error(HttpStatus.FORBIDDEN.getReasonPhrase())
                .message(ex.getMessage() != null ? ex.getMessage() : "Access Denied")
                .path(request.getDescription(false).substring(4))
                .build();

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
    }

    // ResponseStatusException (used for 401, 403, etc.)
    @ExceptionHandler(org.springframework.web.server.ResponseStatusException.class)
    public ResponseEntity<ApiErrorResponse> handleResponseStatus(org.springframework.web.server.ResponseStatusException ex, WebRequest request) {
        ApiErrorResponse errorResponse = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(ex.getStatusCode().value())
                .error(ex.getReason())
                .message(ex.getReason() != null ? ex.getReason() : ex.getStatusCode().toString())
                .path(request.getDescription(false).substring(4))
                .build();

        return ResponseEntity.status(ex.getStatusCode()).body(errorResponse);
    }

    // Runtime exceptions: duplicate email, wrong role, etc.
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiErrorResponse> handleRuntime(RuntimeException ex, WebRequest request) {
        ApiErrorResponse errorResponse = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .message(ex.getMessage())
                .path(request.getDescription(false).substring(4)) // Remove "uri=" prefix
                .build();

        return ResponseEntity.badRequest().body(errorResponse);
    }

    // Database constraint violations
    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleDataIntegrity(org.springframework.dao.DataIntegrityViolationException ex, WebRequest request) {
        String message = ex.getMessage();
        if (message != null && message.contains("password_hash")) {
            message = "Password field error. Please contact support.";
        } else if (message != null && message.contains("created_at") || message != null && message.contains("updated_at")) {
            message = "Database timestamp error. Please try again.";
        } else if (message != null && message.contains("Duplicate entry")) {
            // Extract which field is duplicated for better error message
            if (message.contains("uk_users_username") || message.contains("username")) {
                message = "This username is already taken. Please choose a different username.";
            } else if (message.contains("uk_users_email") || message.contains("email")) {
                message = "This email is already registered. Please use a different email or sign in.";
            } else if (message.contains("uk_contacts_email") || (message.contains("contacts") && message.contains("email"))) {
                message = "A contact with this email already exists. Please use a different email.";
            } else {
                message = "This email or username is already registered. Please use different credentials.";
            }
        }
        
        ApiErrorResponse errorResponse = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .message(message != null ? message : "Data integrity violation")
                .path(request.getDescription(false).substring(4))
                .build();

        return ResponseEntity.badRequest().body(errorResponse);
    }

    // Database connection and query exceptions
    @ExceptionHandler(org.springframework.dao.DataAccessException.class)
    public ResponseEntity<ApiErrorResponse> handleDataAccess(org.springframework.dao.DataAccessException ex, WebRequest request) {
        org.slf4j.LoggerFactory.getLogger(GlobalExceptionHandler.class)
            .error("Database access error: {}", ex.getMessage(), ex);
        
        String message = "Database error occurred. Please try again later.";
        if (ex.getMessage() != null && ex.getMessage().contains("Connection")) {
            message = "Database connection error. Please contact support.";
        }
        
        ApiErrorResponse errorResponse = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .error(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase())
                .message(message)
                .path(request.getDescription(false).substring(4))
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    // Null pointer exceptions
    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<ApiErrorResponse> handleNullPointer(NullPointerException ex, WebRequest request) {
        org.slf4j.LoggerFactory.getLogger(GlobalExceptionHandler.class)
            .error("Null pointer exception: {}", ex.getMessage(), ex);
        
        ApiErrorResponse errorResponse = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .error(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase())
                .message("An unexpected error occurred. Please contact support if this persists.")
                .path(request.getDescription(false).substring(4))
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    // Fallback: any unhandled errors
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleOther(Exception ex, WebRequest request) {
        // Log the full exception for debugging
        org.slf4j.LoggerFactory.getLogger(GlobalExceptionHandler.class)
            .error("Unhandled exception: {}", ex.getMessage(), ex);
        
        String message = ex.getMessage();
        if (message == null || message.isEmpty()) {
            message = "Internal server error. Please check server logs for details.";
        }
        
        ApiErrorResponse errorResponse = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .error(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase())
                .message(message)
                .path(request.getDescription(false).substring(4)) // Remove "uri=" prefix
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
}