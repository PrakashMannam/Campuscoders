package com.campuscoders.backend.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import lombok.extern.slf4j.Slf4j;

// Centralized exception handling across all REST controllers, ensuring consistent JSON error responses for the frontend.
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    // Handles domain-specific business exceptions thrown anywhere in service layers
    // (e.g., duplicate action, resource not found).
    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ErrorDetails> handleCustomException(CustomException ex) {
        ErrorDetails errorDetails = new ErrorDetails(ex.getMessage(), ex.getHttpStatus().value());
        return new ResponseEntity<>(errorDetails, ex.getHttpStatus());
    }

    // Handles Spring's ResponseStatusException (e.g., 404 Not Found, 400 Bad
    // Request, 409 Conflict)
    // Preserves the HTTP status and reason instead of converting to 500
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorDetails> handleResponseStatusException(ResponseStatusException ex) {
        String message = ex.getReason() != null ? ex.getReason() : ex.getStatusCode().toString();
        ErrorDetails errorDetails = new ErrorDetails(message, ex.getStatusCode().value());
        return new ResponseEntity<>(errorDetails, ex.getStatusCode());
    }

    // Handles Phase 2 DTO validation errors (e.g., @NotBlank, @PositiveOrZero)
    // Extracts field-specific violation messages to return inside validationErrors
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDetails> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, String> validationErrors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            validationErrors.put(error.getField(), error.getDefaultMessage());
        }
        ErrorDetails errorDetails = new ErrorDetails("Validation failed", HttpStatus.BAD_REQUEST.value(),
                validationErrors);
        return new ResponseEntity<>(errorDetails, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorDetails> handleUnreadableMessage(HttpMessageNotReadableException ex) {
        ErrorDetails errorDetails = new ErrorDetails("Invalid JSON format", HttpStatus.BAD_REQUEST.value());
        return new ResponseEntity<>(errorDetails, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorDetails> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException ex) {
        ErrorDetails errorDetails = new ErrorDetails("Content type not supported",
                HttpStatus.UNSUPPORTED_MEDIA_TYPE.value());
        return new ResponseEntity<>(errorDetails, HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorDetails> handleAccessDeniedException(AccessDeniedException ex) {
        ErrorDetails errorDetails = new ErrorDetails(
                "Forbidden: You don't have permission to access this resource.",
                HttpStatus.FORBIDDEN.value());
        return new ResponseEntity<>(errorDetails, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorDetails> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        ErrorDetails errorDetails = new ErrorDetails(
                "Request violates a data constraint (duplicate or invalid value).",
                HttpStatus.CONFLICT.value());
        return new ResponseEntity<>(errorDetails, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorDetails> handleMissingParameter(MissingServletRequestParameterException ex) {
        ErrorDetails errorDetails = new ErrorDetails(
                "Missing required parameter: " + ex.getParameterName(),
                HttpStatus.BAD_REQUEST.value());
        return new ResponseEntity<>(errorDetails, HttpStatus.BAD_REQUEST);
    }

    // Catch-all safety fallback for unexpected runtime errors, preventing raw stack
    // traces from leaking to the client.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDetails> handleGlobalException(Exception ex) {
        // 1. Log the full stack trace securely to the server/console
        log.error("Unhandled exception caught in GlobalExceptionHandler", ex);

        // 2. Return a safe, generic message to the client without exposing internals
        ErrorDetails errorDetails = new ErrorDetails(
                "An unexpected internal server error occurred",
                HttpStatus.INTERNAL_SERVER_ERROR.value());
        return new ResponseEntity<>(errorDetails, HttpStatus.INTERNAL_SERVER_ERROR);
    }

}