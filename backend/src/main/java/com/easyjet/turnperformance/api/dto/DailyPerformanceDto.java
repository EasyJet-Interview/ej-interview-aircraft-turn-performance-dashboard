package com.easyjet.turnperformance.api.dto;

public record DailyPerformanceDto(
        String date,
        int turnCount,
        double averageTurnMinutes,
        double slaCompliancePercentage) {
}
