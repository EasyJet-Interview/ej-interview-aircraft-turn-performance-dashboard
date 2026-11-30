package com.easyjet.turnperformance.domain;

import java.util.List;

public record AirportPerformanceSummary(
        String airportCode,
        int turnCount,
        double averageTurnMinutes,
        int turnsMeetingSla,
        int turnsMissingSla,
        double slaCompliancePercentage,
        List<DailyPerformanceSummary> dailyPerformance) {
}
