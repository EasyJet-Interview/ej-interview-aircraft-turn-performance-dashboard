package com.easyjet.turnperformance.api.dto;

import java.util.List;

public record AirportSummaryDto(
        String airportCode,
        int turnCount,
        double averageTurnMinutes,
        int turnsMeetingSla,
        int turnsMissingSla,
        double slaCompliancePercentage,
        List<DailyPerformanceDto> dailyPerformance) {
}
