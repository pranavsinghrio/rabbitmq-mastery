package com.learning.rabbitmq.common;

import java.time.Instant;

/**
 * Tiny envelope used by every controller in this project so REST responses
 * have a uniform shape: {status, message, payload, timestamp}.
 */
public record ApiResponse<T>(String status, String message, T payload, Instant timestamp) {

    public static <T> ApiResponse<T> ok(String message, T payload) {
        return new ApiResponse<>("OK", message, payload, Instant.now());
    }

    public static ApiResponse<Void> ok(String message) {
        return new ApiResponse<>("OK", message, null, Instant.now());
    }
}
