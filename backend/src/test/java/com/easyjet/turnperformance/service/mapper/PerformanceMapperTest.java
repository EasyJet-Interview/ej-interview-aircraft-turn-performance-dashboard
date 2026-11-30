package com.easyjet.turnperformance.service.mapper;

import com.easyjet.turnperformance.api.dto.AirportDetailPerformanceResponse;
import com.easyjet.turnperformance.api.dto.AirportSummaryDto;
import com.easyjet.turnperformance.api.dto.AirportListPerformanceResponse;
import com.easyjet.turnperformance.api.dto.DailyPerformanceDto;
import com.easyjet.turnperformance.domain.AirportPerformanceSummary;
import com.easyjet.turnperformance.domain.DailyPerformanceSummary;
import com.easyjet.turnperformance.domain.EventType;
import com.easyjet.turnperformance.domain.Operation;
import com.easyjet.turnperformance.domain.Turn;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PerformanceMapperTest {

    private final PerformanceMapper mapper = new PerformanceMapper();

    @Test
    void toAirportListPerformanceResponseMapsRangeAndSummaries() {
        AirportPerformanceSummary summary = new AirportPerformanceSummary(
                "LGW",
                2,
                40.0,
                1,
                1,
                50.0,
                List.of(new DailyPerformanceSummary(LocalDate.parse("2026-08-03"), 2, 40.0, 50.0)));

        AirportListPerformanceResponse response = mapper.toAirportListPerformanceResponse(
                LocalDate.parse("2026-08-03"),
                LocalDate.parse("2026-08-09"),
                List.of(summary));

        assertEquals("2026-08-03", response.from());
        assertEquals("2026-08-09", response.to());
        assertEquals(1, response.airports().size());

        AirportSummaryDto airport = response.airports().get(0);
        assertEquals("LGW", airport.airportCode());
        assertEquals(2, airport.turnCount());
        assertEquals(40.0, airport.averageTurnMinutes());
        assertEquals(1, airport.turnsMeetingSla());
        assertEquals(1, airport.turnsMissingSla());
        assertEquals(50.0, airport.slaCompliancePercentage());
        assertEquals(List.of(new DailyPerformanceDto("2026-08-03", 2, 40.0, 50.0)), airport.dailyPerformance());
    }

    @Test
    void toAirportListPerformanceResponseMapsEmptySummaries() {
        AirportListPerformanceResponse response = mapper.toAirportListPerformanceResponse(
                LocalDate.parse("2026-01-01"),
                LocalDate.parse("2026-01-02"),
                List.of());

        assertEquals("2026-01-01", response.from());
        assertEquals("2026-01-02", response.to());
        assertEquals(List.of(), response.airports());
    }

    @Test
    void toAirportDetailPerformanceResponseMapsSummaryAndTurnDetails() {
        AirportPerformanceSummary summary = new AirportPerformanceSummary(
                "LGW",
                1,
                34.0,
                1,
                0,
                100.0,
                List.of(new DailyPerformanceSummary(LocalDate.parse("2026-08-03"), 1, 34.0, 100.0)));
        Turn turn = new Turn(
                "EZY8101",
                "LGW",
                LocalDateTime.parse("2026-08-03T06:02:00"),
                LocalDateTime.parse("2026-08-03T06:36:00"),
                34,
                40,
                true,
                List.of(new Operation(
                        EventType.AIRCRAFT_UNLOADING,
                        LocalDateTime.parse("2026-08-03T06:04:00"),
                        LocalDateTime.parse("2026-08-03T06:10:00"),
                        6)));

        AirportDetailPerformanceResponse response = mapper.toAirportDetailPerformanceResponse(
                LocalDate.parse("2026-08-03"),
                LocalDate.parse("2026-08-09"),
                summary,
                List.of(turn));

        assertEquals("LGW", response.airportCode());
        assertEquals("2026-08-03", response.from());
        assertEquals("2026-08-09", response.to());
        assertEquals(1, response.turnCount());
        assertEquals(34.0, response.averageTurnMinutes());
        assertTrue(response.turns().get(0).metSla());
        assertEquals("aircraftUnloading", response.turns().get(0).operations().get(0).eventType());
        assertEquals(6, response.turns().get(0).operations().get(0).durationMinutes());
    }
}
