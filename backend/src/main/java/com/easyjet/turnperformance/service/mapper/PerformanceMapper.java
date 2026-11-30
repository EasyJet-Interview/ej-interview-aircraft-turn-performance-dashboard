package com.easyjet.turnperformance.service.mapper;

import com.easyjet.turnperformance.api.dto.AirportDetailPerformanceResponse;
import com.easyjet.turnperformance.api.dto.AirportListPerformanceResponse;
import com.easyjet.turnperformance.api.dto.AirportSummaryDto;
import com.easyjet.turnperformance.api.dto.DailyPerformanceDto;
import com.easyjet.turnperformance.api.dto.OperationDto;
import com.easyjet.turnperformance.api.dto.TurnDto;
import com.easyjet.turnperformance.domain.AirportPerformanceSummary;
import com.easyjet.turnperformance.domain.DailyPerformanceSummary;
import com.easyjet.turnperformance.domain.Operation;
import com.easyjet.turnperformance.domain.Turn;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Maps performance domain models to API response DTOs.
 */
@Component
public class PerformanceMapper {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    /**
     * Builds the list-performance response for an inclusive date range.
     *
     * @param from      inclusive start date
     * @param to        inclusive end date
     * @param summaries per-airport KPI summaries
     * @return API response for all airports in range
     */
    public AirportListPerformanceResponse toAirportListPerformanceResponse(
            LocalDate from,
            LocalDate to,
            List<AirportPerformanceSummary> summaries) {
        List<AirportSummaryDto> airports = summaries.stream()
                .map(this::toAirportSummaryDto)
                .toList();
        return new AirportListPerformanceResponse(from.toString(), to.toString(), airports);
    }

    /**
     * Builds the detail-performance response for one airport, including turns.
     *
     * @param from     inclusive start date
     * @param to       inclusive end date
     * @param summary  airport KPI summary
     * @param turns    turns for that airport in range
     * @return API response with KPIs and turn/operation detail
     */
    public AirportDetailPerformanceResponse toAirportDetailPerformanceResponse(
            LocalDate from,
            LocalDate to,
            AirportPerformanceSummary summary,
            List<Turn> turns) {
        List<DailyPerformanceDto> daily = summary.dailyPerformance().stream()
                .map(this::toDailyPerformanceDto)
                .toList();
        List<TurnDto> turnDtos = turns.stream().map(this::toTurnDto).toList();

        return new AirportDetailPerformanceResponse(
                summary.airportCode(),
                from.toString(),
                to.toString(),
                summary.turnCount(),
                summary.averageTurnMinutes(),
                summary.turnsMeetingSla(),
                summary.turnsMissingSla(),
                summary.slaCompliancePercentage(),
                daily,
                turnDtos);
    }

    /**
     * Maps one airport KPI summary to its API DTO.
     *
     * @param summary domain airport summary
     * @return airport summary DTO
     */
    public AirportSummaryDto toAirportSummaryDto(AirportPerformanceSummary summary) {
        List<DailyPerformanceDto> daily = summary.dailyPerformance().stream()
                .map(this::toDailyPerformanceDto)
                .toList();

        return new AirportSummaryDto(
                summary.airportCode(),
                summary.turnCount(),
                summary.averageTurnMinutes(),
                summary.turnsMeetingSla(),
                summary.turnsMissingSla(),
                summary.slaCompliancePercentage(),
                daily);
    }

    /**
     * Maps one daily KPI row to its API DTO.
     *
     * @param day domain daily summary
     * @return daily performance DTO
     */
    public DailyPerformanceDto toDailyPerformanceDto(DailyPerformanceSummary day) {
        return new DailyPerformanceDto(
                day.date().toString(),
                day.turnCount(),
                day.averageTurnMinutes(),
                day.slaCompliancePercentage());
    }

    private TurnDto toTurnDto(Turn turn) {
        List<OperationDto> operations = turn.operations().stream()
                .map(this::toOperationDto)
                .toList();

        return new TurnDto(
                turn.flightNumber(),
                formatDateTime(turn.arrivalDateTime()),
                formatDateTime(turn.departureDateTime()),
                turn.totalTurnMinutes(),
                turn.slaTargetMinutes(),
                turn.metSla(),
                operations);
    }

    private OperationDto toOperationDto(Operation operation) {
        return new OperationDto(
                operation.eventType().wireValue(),
                formatDateTime(operation.startedAt()),
                formatDateTime(operation.completedAt()),
                operation.durationMinutes());
    }

    private String formatDateTime(LocalDateTime value) {
        return DATE_TIME.format(value);
    }
}
