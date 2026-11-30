package com.easyjet.turnperformance.api.dto;

import java.util.List;

/**
 * Response for GET /api/airports/performance — KPIs for every airport in range.
 */
public record AirportListPerformanceResponse(
        String from,
        String to,
        List<AirportSummaryDto> airports) {
}
