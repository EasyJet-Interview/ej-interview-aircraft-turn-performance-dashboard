package com.easyjet.turnperformance.api.dto;

public record OperationDto(
        String eventType,
        String startedAt,
        String completedAt,
        long durationMinutes) {
}
