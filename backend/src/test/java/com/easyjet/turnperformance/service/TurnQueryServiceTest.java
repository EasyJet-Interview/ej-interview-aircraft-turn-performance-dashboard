package com.easyjet.turnperformance.service;

import com.easyjet.turnperformance.api.dto.AirportDetailPerformanceResponse;
import com.easyjet.turnperformance.api.dto.AirportListPerformanceResponse;
import com.easyjet.turnperformance.api.exception.InvalidDateRangeException;
import com.easyjet.turnperformance.api.exception.UnknownAirportException;
import com.easyjet.turnperformance.domain.AirportPerformanceSummary;
import com.easyjet.turnperformance.domain.DailyPerformanceSummary;
import com.easyjet.turnperformance.domain.EventType;
import com.easyjet.turnperformance.domain.Operation;
import com.easyjet.turnperformance.domain.Turn;
import com.easyjet.turnperformance.repository.TurnRepository;
import com.easyjet.turnperformance.service.mapper.PerformanceMapper;
import com.easyjet.turnperformance.validation.DateRangeValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TurnQueryServiceTest {

    @Mock
    private TurnRepository turnRepository;

    @Mock
    private PerformanceAggregator performanceAggregator;

    private TurnQueryService turnQueryService;

    @BeforeEach
    void setUp() {
        turnQueryService = new TurnQueryService(
                turnRepository,
                performanceAggregator,
                new DateRangeValidator(),
                new PerformanceMapper());
    }

    @Test
    void getAirportListPerformanceUsesInclusiveDateFilterAndAggregator() {
        LocalDate day = LocalDate.parse("2026-08-03");
        List<Turn> turns = List.of(new Turn(
                "EZY8101",
                "LGW",
                LocalDateTime.parse("2026-08-03T06:02:00"),
                LocalDateTime.parse("2026-08-03T06:36:00"),
                34,
                40,
                true,
                List.of()));

        when(turnRepository.findByArrivalDateBetween(day, day)).thenReturn(turns);
        when(performanceAggregator.summarizeByAirport(turns)).thenReturn(List.of(
                new AirportPerformanceSummary("LGW", 1, 34.0, 1, 0, 100.0, List.of())));

        AirportListPerformanceResponse response = turnQueryService.getAirportListPerformance(day, day);

        assertEquals("2026-08-03", response.from());
        assertEquals(1, response.airports().size());
        assertEquals("LGW", response.airports().get(0).airportCode());
        assertEquals(34.0, response.airports().get(0).averageTurnMinutes());
    }

    @Test
    void getAirportListPerformanceMapsDailyPerformanceRows() {
        LocalDate from = LocalDate.parse("2026-08-03");
        LocalDate to = LocalDate.parse("2026-08-09");
        List<Turn> turns = List.of();
        when(turnRepository.findByArrivalDateBetween(from, to)).thenReturn(turns);
        when(performanceAggregator.summarizeByAirport(turns)).thenReturn(List.of(
                new AirportPerformanceSummary(
                        "LGW",
                        2,
                        40.0,
                        1,
                        1,
                        50.0,
                        List.of(new DailyPerformanceSummary(from, 2, 40.0, 50.0)))));

        AirportListPerformanceResponse response = turnQueryService.getAirportListPerformance(from, to);

        assertEquals(1, response.airports().get(0).dailyPerformance().size());
        assertEquals("2026-08-03", response.airports().get(0).dailyPerformance().get(0).date());
        assertEquals(50.0, response.airports().get(0).dailyPerformance().get(0).slaCompliancePercentage());
    }

    @Test
    void getAirportListPerformanceRejectsInvertedDateRange() {
        assertThrows(
                InvalidDateRangeException.class,
                () -> turnQueryService.getAirportListPerformance(
                        LocalDate.parse("2026-08-09"),
                        LocalDate.parse("2026-08-03")));

        verifyNoInteractions(turnRepository, performanceAggregator);
    }

    @Test
    void getAirportDetailPerformanceReturnsSummaryAndTurnsForKnownAirport() {
        LocalDate from = LocalDate.parse("2026-08-03");
        LocalDate to = LocalDate.parse("2026-08-03");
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
        List<Turn> turns = List.of(turn);
        AirportPerformanceSummary summary = new AirportPerformanceSummary(
                "LGW", 1, 34.0, 1, 0, 100.0, List.of());

        when(turnRepository.isKnownAirport("LGW")).thenReturn(true);
        when(turnRepository.findByAirportCodeAndArrivalDateBetween("LGW", from, to)).thenReturn(turns);
        when(performanceAggregator.summarizeAirport("LGW", turns)).thenReturn(summary);

        AirportDetailPerformanceResponse response = turnQueryService.getAirportDetailPerformance("lgw", from, to);

        assertEquals("LGW", response.airportCode());
        assertEquals(1, response.turnCount());
        assertEquals(1, response.turns().size());
        assertEquals("EZY8101", response.turns().get(0).flightNumber());
        assertEquals("aircraftUnloading", response.turns().get(0).operations().get(0).eventType());
    }

    @Test
    void getAirportDetailPerformanceReturnsEmptyTurnsForKnownAirportWithNoData() {
        LocalDate from = LocalDate.parse("2026-01-01");
        LocalDate to = LocalDate.parse("2026-01-02");
        List<Turn> turns = List.of();
        AirportPerformanceSummary summary = new AirportPerformanceSummary(
                "LGW", 0, 0.0, 0, 0, 0.0, List.of());

        when(turnRepository.isKnownAirport("LGW")).thenReturn(true);
        when(turnRepository.findByAirportCodeAndArrivalDateBetween("LGW", from, to)).thenReturn(turns);
        when(performanceAggregator.summarizeAirport("LGW", turns)).thenReturn(summary);

        AirportDetailPerformanceResponse response = turnQueryService.getAirportDetailPerformance("LGW", from, to);

        assertEquals(0, response.turnCount());
        assertTrue(response.turns().isEmpty());
    }

    @Test
    void getAirportDetailPerformanceRejectsUnknownAirport() {
        when(turnRepository.isKnownAirport("XXX")).thenReturn(false);

        assertThrows(
                UnknownAirportException.class,
                () -> turnQueryService.getAirportDetailPerformance(
                        "XXX",
                        LocalDate.parse("2026-08-03"),
                        LocalDate.parse("2026-08-09")));

        verifyNoInteractions(performanceAggregator);
    }

    @Test
    void getAirportDetailPerformanceRejectsInvertedDateRange() {
        assertThrows(
                InvalidDateRangeException.class,
                () -> turnQueryService.getAirportDetailPerformance(
                        "LGW",
                        LocalDate.parse("2026-08-09"),
                        LocalDate.parse("2026-08-03")));

        verifyNoInteractions(turnRepository, performanceAggregator);
    }
}
