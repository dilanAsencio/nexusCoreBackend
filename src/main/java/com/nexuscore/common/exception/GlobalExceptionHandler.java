package com.nexuscore.common.exception;

import com.nexuscore.auth.exception.AccountLockedException;
import com.nexuscore.auth.exception.InvalidCredentialsException;
import com.nexuscore.publiccontent.exception.PublicApiException;
import com.nexuscore.publiccontent.exception.SchemaNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AccountLockedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccountLocked(AccountLockedException ex) {
        return ResponseEntity.status(HttpStatus.LOCKED)
                .body(ApiResponse.error(
                        ex.getMessage(),
                        "ACCOUNT_LOCKED"));
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidCredentials(InvalidCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error(
                        ex.getMessage(),
                        "INVALID_CREDENTIALS"));
    }

    @ExceptionHandler(SchemaNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleSchemaNotFound(SchemaNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(
                        ex.getMessage(),
                        "SCHEMA_NOT_FOUND"));
    }

    @ExceptionHandler(PublicApiException.class)
    public ResponseEntity<ApiResponse<Void>> handlePublicApiException(PublicApiException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(
                        ex.getMessage(),
                        "PUBLIC_API_ERROR"));
    }

    // (Opcional) catcher genérico
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneric(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error(
                        "Unexpected error",
                        "INTERNAL_ERROR"));
    }
}
