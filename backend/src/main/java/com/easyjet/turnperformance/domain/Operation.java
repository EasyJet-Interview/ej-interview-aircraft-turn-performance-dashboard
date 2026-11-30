package com.easyjet.turnperformance.domain;

import java.time.LocalDateTime;

public record Operation(
        EventType eventType,
        LocalDateTime startedAt,
        LocalDateTime completedAt,
        long durationMinutes) {
}
