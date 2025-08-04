package com.nexuscore.common.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Standardized API response wrapper for NexusCore Academic platform.
 * 
 * This class provides a consistent response format across all API endpoints,
 * including success and error responses. It includes metadata such as
 * timestamp, status, and optional error details.
 * 
 * @param <T> Type of data being returned
 * 
 * @author NexusCore Development Team
 * @version 1.0
 * @since 2025-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    /**
     * Indicates if the operation was successful
     */
    private Boolean success;

    /**
     * Human-readable message describing the result
     */
    private String message;

    /**
     * The actual data payload
     */
    private T data;

    /**
     * Timestamp when the response was generated
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    /**
     * Error details (only present for error responses)
     */
    private ErrorDetails error;

    /**
     * Request path that generated this response
     */
    private String path;

    /**
     * HTTP status code
     */
    private Integer status;

    /**
     * Creates a successful response with data
     * 
     * @param <T> Type of data
     * @param message Success message
     * @param data Response data
     * @return Successful ApiResponse
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
            .success(true)
            .message(message)
            .data(data)
            .timestamp(LocalDateTime.now())
            .build();
    }

    /**
     * Creates a successful response without data
     * 
     * @param message Success message
     * @return Successful ApiResponse with no data
     */
    public static ApiResponse<Void> success(String message) {
        return ApiResponse.<Void>builder()
            .success(true)
            .message(message)
            .timestamp(LocalDateTime.now())
            .build();
    }

    /**
     * Creates an error response with basic error information
     * 
     * @param <T> Type of data (usually null for errors)
     * @param message Error message
     * @param errorCode Error code identifier
     * @return Error ApiResponse
     */
    public static <T> ApiResponse<T> error(String message, String errorCode) {
        return ApiResponse.<T>builder()
            .success(false)
            .message(message)
            .error(ErrorDetails.builder()
                .code(errorCode)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build())
            .timestamp(LocalDateTime.now())
            .build();
    }

    /**
     * Creates an error response with detailed error information
     * 
     * @param <T> Type of data (usually null for errors)
     * @param message Error message
     * @param errorCode Error code identifier
     * @param details Additional error details
     * @return Error ApiResponse with details
     */
    public static <T> ApiResponse<T> error(String message, String errorCode, String details) {
        return ApiResponse.<T>builder()
            .success(false)
            .message(message)
            .error(ErrorDetails.builder()
                .code(errorCode)
                .message(message)
                .details(details)
                .timestamp(LocalDateTime.now())
                .build())
            .timestamp(LocalDateTime.now())
            .build();
    }

    /**
     * Creates an error response with HTTP status
     * 
     * @param <T> Type of data (usually null for errors)
     * @param message Error message
     * @param errorCode Error code identifier
     * @param status HTTP status code
     * @return Error ApiResponse with status
     */
    public static <T> ApiResponse<T> error(String message, String errorCode, Integer status) {
        return ApiResponse.<T>builder()
            .success(false)
            .message(message)
            .status(status)
            .error(ErrorDetails.builder()
                .code(errorCode)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build())
            .timestamp(LocalDateTime.now())
            .build();
    }

    /**
     * Creates an error response from an exception
     * 
     * @param <T> Type of data (usually null for errors)
     * @param message Error message
     * @param exception Exception that caused the error
     * @return Error ApiResponse from exception
     */
    public static <T> ApiResponse<T> fromException(String message, Exception exception) {
        return ApiResponse.<T>builder()
            .success(false)
            .message(message)
            .error(ErrorDetails.builder()
                .code(exception.getClass().getSimpleName())
                .message(message)
                .details(exception.getMessage())
                .timestamp(LocalDateTime.now())
                .build())
            .timestamp(LocalDateTime.now())
            .build();
    }

    /**
     * Creates a failure response with a message (shortcut for error with default code).
     *
     * @param message Failure message
     * @return Error ApiResponse
     */
    public static <T> ApiResponse<T> failure(String message) {
        return error(message, "FAILURE");
    }

    /**
     * Sets the request path for this response
     * 
     * @param path Request path
     * @return This ApiResponse for method chaining
     */
    public ApiResponse<T> withPath(String path) {
        this.path = path;
        return this;
    }

    /**
     * Sets the HTTP status for this response
     * 
     * @param status HTTP status code
     * @return This ApiResponse for method chaining
     */
    public ApiResponse<T> withStatus(Integer status) {
        this.status = status;
        return this;
    }

    /**
     * Error details nested class for structured error information
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ErrorDetails {

        /**
         * Error code identifier
         */
        private String code;

        /**
         * Error message
         */
        private String message;

        /**
         * Additional error details or stack trace information
         */
        private String details;

        /**
         * Field-specific validation errors
         */
        private java.util.Map<String, String> fieldErrors;

        /**
         * Timestamp when the error occurred
         */
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
        @Builder.Default
        private LocalDateTime timestamp = LocalDateTime.now();

        /**
         * Additional context information
         */
        private java.util.Map<String, Object> context;
    }
}