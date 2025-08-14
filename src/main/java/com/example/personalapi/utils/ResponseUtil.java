package com.example.personalapi.utils;

import com.example.personalapi.dto.BaseResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * Utility class for creating standardized API responses
 * Uses JCode constants for consistent response codes
 */
public final class ResponseUtil {

    // Private constructor to prevent instantiation
    private ResponseUtil() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    // ========== Success Responses ==========

    public static <T> ResponseEntity<BaseResponse<T>> success(T data) {
        return ResponseEntity.ok(BaseResponse.success(data));
    }

    public static <T> ResponseEntity<BaseResponse<T>> success(T data, String message) {
        return ResponseEntity.ok(BaseResponse.success(data, message));
    }

    public static ResponseEntity<BaseResponse<Void>> success(String message) {
        return ResponseEntity.ok(BaseResponse.success(null, message));
    }

    public static <T> ResponseEntity<BaseResponse<T>> created(T data) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success(data, "Resource created successfully"));
    }

    public static <T> ResponseEntity<BaseResponse<T>> created(T data, String message) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success(data, message));
    }

    // ========== Error Responses ==========

    public static <T> ResponseEntity<BaseResponse<T>> badRequest(String message) {
        return ResponseEntity.badRequest()
                .body(BaseResponse.error(message));
    }

    public static <T> ResponseEntity<BaseResponse<T>> badRequest(String message, Object errors) {
        return ResponseEntity.badRequest()
                .body(BaseResponse.error(message, errors));
    }

    public static <T> ResponseEntity<BaseResponse<T>> unauthorized(String message) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(BaseResponse.error(message));
    }

    public static <T> ResponseEntity<BaseResponse<T>> forbidden(String message) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(BaseResponse.error(message));
    }

    public static <T> ResponseEntity<BaseResponse<T>> notFound(String message) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(BaseResponse.error(message));
    }

    public static <T> ResponseEntity<BaseResponse<T>> conflict(String message) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(BaseResponse.error(message));
    }

    public static <T> ResponseEntity<BaseResponse<T>> unprocessableEntity(String message, Object errors) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(BaseResponse.error(message, errors));
    }

    public static <T> ResponseEntity<BaseResponse<T>> tooManyRequests(String message) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(BaseResponse.error(message));
    }

    public static <T> ResponseEntity<BaseResponse<T>> internalServerError(String message) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(BaseResponse.error(message));
    }

    public static <T> ResponseEntity<BaseResponse<T>> serviceUnavailable(String message) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(BaseResponse.error(message));
    }

    // ========== Generic Error Response ==========

    public static <T> ResponseEntity<BaseResponse<T>> error(String message, HttpStatus status) {
        return ResponseEntity.status(status)
                .body(BaseResponse.error(message));
    }

    public static <T> ResponseEntity<BaseResponse<T>> error(String message, Object errors, HttpStatus status) {
        return ResponseEntity.status(status)
                .body(BaseResponse.error(message, errors));
    }
}
