package com.easyjet.turnperformance.domain;

import java.time.LocalDate;

public record DailyPerformanceSummary(
        LocalDate date,
        int turnCount,
        double averageTurnMinutes,
        double slaCompliancePercentage) {
}
