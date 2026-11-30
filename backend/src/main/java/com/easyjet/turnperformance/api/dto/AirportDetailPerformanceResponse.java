package com.easyjet.turnperformance.api.dto;

import java.util.List;

/**
 * Response for GET /api/airports/{airportCode}/performance — one airport plus turn detail.
 */
public record AirportDetailPerformanceResponse(
        String airportCode,
        String from,
        String to,
        int turnCount,
        double averageTurnMinutes,
        int turnsMeetingSla,
        int turnsMissingSla,
        double slaCompliancePercentage,
        List<DailyPerformanceDto> dailyPerformance,
        List<TurnDto> turns) {
}
