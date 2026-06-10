package com.example.customerapi.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private static final String CUSTOMER_NOT_FOUND_MESSAGE = "Customer not found.";
    private static final String ACCESS_DENIED_MESSAGE = "Access denied.";
    private static final String VALIDATION_FAILED_MESSAGE = "Invalid request payload.";
    private static final String BAD_REQUEST_MESSAGE = "Invalid request.";
    private static final String INTERNAL_SERVER_ERROR_MESSAGE = "Unexpected error occurred.";

    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(CustomerNotFoundException ex) {
        log.warn("Customer not found exception occurred.");

        return buildResponse(
                HttpStatus.NOT_FOUND,
                CUSTOMER_NOT_FOUND_MESSAGE
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(AccessDeniedException ex) {
        log.warn("Access denied exception occurred.");

        return buildResponse(
                HttpStatus.FORBIDDEN,
                ACCESS_DENIED_MESSAGE
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        log.warn("Request validation failed. Number of validation errors: {}",
                ex.getBindingResult().getFieldErrorCount()
        );

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                VALIDATION_FAILED_MESSAGE
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequest(IllegalArgumentException ex) {
        log.warn("Bad request exception occurred." + ex.getMessage());

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                BAD_REQUEST_MESSAGE
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneralException(Exception ex) {
        log.error("Unexpected exception occurred.", ex);

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                INTERNAL_SERVER_ERROR_MESSAGE
        );
    }

    private ResponseEntity<Map<String, Object>> buildResponse(HttpStatus status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);

        return ResponseEntity.status(status).body(body);
    }
}