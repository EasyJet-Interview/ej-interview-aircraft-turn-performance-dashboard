package com.easyjet.turnperformance.service;

import com.easyjet.turnperformance.domain.AirportPerformanceSummary;
import com.easyjet.turnperformance.domain.DailyPerformanceSummary;
import com.easyjet.turnperformance.domain.Turn;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PerformanceAggregatorTest {

    private final PerformanceAggregator aggregator = new PerformanceAggregator();

    @Test
    void summarizeByAirportComputesAveragesComplianceAndDailyBuckets() {
        List<Turn> turns = List.of(
                turn("LGW", "EZY1", "2026-08-03T06:00:00", 30, true),
                turn("LGW", "EZY2", "2026-08-03T08:00:00", 50, false),
                turn("LTN", "EZY3", "2026-08-04T07:00:00", 40, true)
        );

        List<AirportPerformanceSummary> summaries = aggregator.summarizeByAirport(turns);

        assertEquals(2, summaries.size());

        AirportPerformanceSummary lgw = summaries.get(0);
        assertEquals("LGW", lgw.airportCode());
        assertEquals(2, lgw.turnCount());
        assertEquals(40.0, lgw.averageTurnMinutes());
        assertEquals(1, lgw.turnsMeetingSla());
        assertEquals(1, lgw.turnsMissingSla());
        assertEquals(50.0, lgw.slaCompliancePercentage());
        assertEquals(1, lgw.dailyPerformance().size());
        assertEquals("2026-08-03", lgw.dailyPerformance().get(0).date().toString());

        AirportPerformanceSummary ltn = summaries.get(1);
        assertEquals("LTN", ltn.airportCode());
        assertEquals(1, ltn.turnCount());
        assertEquals(100.0, ltn.slaCompliancePercentage());
    }

    @Test
    void summarizeAirportReturnsZerosWhenNoTurns() {
        AirportPerformanceSummary summary = aggregator.summarizeAirport("LGW", List.of());

        assertEquals("LGW", summary.airportCode());
        assertEquals(0, summary.turnCount());
        assertEquals(0.0, summary.averageTurnMinutes());
        assertEquals(0, summary.turnsMeetingSla());
        assertEquals(0, summary.turnsMissingSla());
        assertEquals(0.0, summary.slaCompliancePercentage());
        assertEquals(List.of(), summary.dailyPerformance());
    }

    @Test
    void summarizeByAirportReturnsEmptyListWhenNoTurns() {
        assertEquals(List.of(), aggregator.summarizeByAirport(List.of()));
    }

    private static Turn turn(
            String airport,
            String flight,
            String arrival,
            long totalMinutes,
            boolean metSla) {
        LocalDateTime arrivalDateTime = LocalDateTime.parse(arrival);
        return new Turn(
                flight,
                airport,
                arrivalDateTime,
                arrivalDateTime.plusMinutes(totalMinutes),
                totalMinutes,
                40,
                metSla,
                List.of());
    }
}
