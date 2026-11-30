package com.easyjet.turnperformance.api.error;

public record ApiErrorResponse(
        int status,
        String error,
        String message,
        String path) {
}
