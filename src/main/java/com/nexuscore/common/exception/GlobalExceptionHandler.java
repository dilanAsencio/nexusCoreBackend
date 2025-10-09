package com.nexuscore.common.exception;

import com.nexuscore.auth.exception.AccountLockedException;
import com.nexuscore.auth.exception.InvalidCredentialsException;
import com.nexuscore.publiccontent.exception.PublicApiException;
import com.nexuscore.publiccontent.exception.SchemaNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

/**
 * Global exception handler for the application.
 * Provides consistent error responses using the ApiResponse structure and ErrorCode enum.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles BusinessException.
     * Uses the ErrorCode from the exception to determine the HTTP status and error code.
     * 
     * @param ex the BusinessException
     * @return ResponseEntity with error details and dynamic HTTP status
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(BusinessException ex) {
        log.warn("Business exception occurred: {} - Code: {}", ex.getMessage(), ex.getErrorCodeString());
        
        return ResponseEntity.status(ex.getHttpStatus())
                .body(ApiResponse.error(
                        ex.getMessage(),
                        ex.getErrorCodeString()));
    }

    /**
     * Handles ResourceNotFoundException.
     * Uses the ErrorCode from the exception to determine the HTTP status and error code.
     * Constructs a detailed message including resource type and ID if available.
     * 
     * @param ex the ResourceNotFoundException
     * @return ResponseEntity with error details and HTTP 404 (or dynamic status from ErrorCode)
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleResourceNotFoundException(ResourceNotFoundException ex) {
        String message = ex.getMessage();
        if (ex.getResourceType() != null && ex.getResourceId() != null) {
            message = String.format("%s not found with ID: %s", ex.getResourceType(), ex.getResourceId());
        }
        
        log.info("Resource not found: {} - Code: {}", message, ex.getErrorCodeString());
        
        return ResponseEntity.status(ex.getHttpStatus())
                .body(ApiResponse.error(
                        message,
                        ex.getErrorCodeString()));
    }

    /**
     * Handles Spring validation exceptions (e.g., @Valid on request bodies).
     * Extracts field errors and constructs a detailed validation message.
     * Returns HTTP 400 (Bad Request) with validation error code.
     * 
     * @param ex the MethodArgumentNotValidException
     * @return ResponseEntity with validation error details
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(MethodArgumentNotValidException ex) {
        String errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> String.format("%s: %s", error.getField(), error.getDefaultMessage()))
                .collect(Collectors.joining("; "));
        
        String message = "Validation failed: " + errors;
        log.warn("Validation exception: {}", message);
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(
                        message,
                        ErrorCode.VALIDATION_001.getCode()));
    }

    /**
     * Handles AccountLockedException.
     * Returns HTTP 423 (Locked) status.
     * 
     * @param ex the AccountLockedException
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(AccountLockedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccountLocked(AccountLockedException ex) {
        log.warn("Account locked: {}", ex.getMessage());
        
        return ResponseEntity.status(HttpStatus.LOCKED)
                .body(ApiResponse.error(
                        ex.getMessage(),
                        "ACCOUNT_LOCKED"));
    }

    /**
     * Handles InvalidCredentialsException.
     * Returns HTTP 401 (Unauthorized) status.
     * 
     * @param ex the InvalidCredentialsException
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidCredentials(InvalidCredentialsException ex) {
        log.warn("Invalid credentials attempt: {}", ex.getMessage());
        
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error(
                        ex.getMessage(),
                        "INVALID_CREDENTIALS"));
    }

    /**
     * Handles SchemaNotFoundException.
     * Returns HTTP 404 (Not Found) status.
     * 
     * @param ex the SchemaNotFoundException
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(SchemaNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleSchemaNotFound(SchemaNotFoundException ex) {
        log.info("Schema not found: {}", ex.getMessage());
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(
                        ex.getMessage(),
                        "SCHEMA_NOT_FOUND"));
    }

    /**
     * Handles PublicApiException.
     * Returns HTTP 400 (Bad Request) status.
     * 
     * @param ex the PublicApiException
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(PublicApiException.class)
    public ResponseEntity<ApiResponse<Void>> handlePublicApiException(PublicApiException ex) {
        log.warn("Public API exception: {}", ex.getMessage());
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(
                        ex.getMessage(),
                        "PUBLIC_API_ERROR"));
    }

    /**
     * Generic exception handler for any unhandled exceptions.
     * Logs the full stack trace and returns HTTP 500 (Internal Server Error).
     * Uses ErrorCode.INTERNAL_ERROR for consistent error reporting.
     * 
     * @param ex the unhandled Exception
     * @return ResponseEntity with generic error details
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneric(Exception ex) {
        log.error("Unexpected error occurred: {} - Exception type: {}", 
                ex.getMessage(), ex.getClass().getSimpleName(), ex);
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error(
                        "An unexpected error occurred. Please contact support if the problem persists.",
                        ErrorCode.INTERNAL_ERROR.getCode()));
    }
}
