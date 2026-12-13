package com.example.slotbooking.common;

import java.time.Instant;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ApiException.class)
    ResponseEntity<?> handleApi(ApiException ex) { return ResponseEntity.status(ex.getStatus()).body(body(ex.getStatus().value(), ex.getMessage())); }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream().findFirst().map(e -> e.getField() + ": " + e.getDefaultMessage()).orElse("Validation failed");
        return ResponseEntity.badRequest().body(body(400, message));
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<?> handleConflict(DataIntegrityViolationException ex) { return ResponseEntity.status(409).body(body(409, "The request conflicts with an existing slot or booking.")); }
    @ExceptionHandler(BadCredentialsException.class)
    ResponseEntity<?> handleCredentials(BadCredentialsException ex) { return ResponseEntity.status(401).body(body(401, "Invalid email or password")); }
    private Map<String, Object> body(int status, String message) { return Map.of("timestamp", Instant.now(), "status", status, "error", message); }
}
