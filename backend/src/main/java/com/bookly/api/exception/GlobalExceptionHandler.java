package com.bookly.api.exception;

import java.util.LinkedHashMap;
import java.util.Map;
import com.bookly.api.user.EmailAlreadyRegisteredException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiValidationError> handleResponseStatusException(ResponseStatusException exception) {
        int status = exception.getStatusCode().value();
        String message = exception.getReason() == null ? "Request failed" : exception.getReason();
        return ResponseEntity.status(exception.getStatusCode()).body(new ApiValidationError(
                status, message, Map.of()
        ));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiValidationError> handleAuthenticationException(AuthenticationException exception) {
        return ResponseEntity.status(401).body(new ApiValidationError(
                401, "Invalid email or password", Map.of()
        ));
    }

    @ExceptionHandler(EmailAlreadyRegisteredException.class)
    public ResponseEntity<ApiValidationError> handleEmailAlreadyRegisteredException(
            EmailAlreadyRegisteredException exception
    ) {
        return ResponseEntity.status(409).body(new ApiValidationError(
                409, "Email already registered", Map.of()
        ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiValidationError> handleValidationException(MethodArgumentNotValidException exception) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();

        for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
            fieldErrors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }

        ApiValidationError response = new ApiValidationError(
                400,
                "Validation failed",
                fieldErrors
        );

        return ResponseEntity.badRequest().body(response);
    }
}
