package com.easyjet.turnperformance.service;

import com.easyjet.turnperformance.api.dto.AirportDetailPerformanceResponse;
import com.easyjet.turnperformance.api.dto.AirportListPerformanceResponse;
import com.easyjet.turnperformance.api.exception.UnknownAirportException;
import com.easyjet.turnperformance.domain.AirportPerformanceSummary;
import com.easyjet.turnperformance.domain.Turn;
import com.easyjet.turnperformance.repository.TurnRepository;
import com.easyjet.turnperformance.service.mapper.PerformanceMapper;
import com.easyjet.turnperformance.validation.DateRangeValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 * Orchestrates performance queries for the airport APIs.
 *
 * <p>Validates the inclusive date range, loads reconstructed turns, aggregates KPIs,
 * and maps results to response DTOs.
 */
@Service
public class TurnQueryService {

    private static final Logger log = LoggerFactory.getLogger(TurnQueryService.class);

    private final TurnRepository turnRepository;
    private final PerformanceAggregator performanceAggregator;
    private final DateRangeValidator dateRangeValidator;
    private final PerformanceMapper performanceMapper;

    public TurnQueryService(
            TurnRepository turnRepository,
            PerformanceAggregator performanceAggregator,
            DateRangeValidator dateRangeValidator,
            PerformanceMapper performanceMapper) {
        this.turnRepository = turnRepository;
        this.performanceAggregator = performanceAggregator;
        this.dateRangeValidator = dateRangeValidator;
        this.performanceMapper = performanceMapper;
    }

    /**
     * Returns KPI summaries for every airport with turns in the inclusive date range.
     * Airports with no matching turns are omitted.
     *
     * @param from inclusive start date
     * @param to   inclusive end date
     * @return performance response for all airports in range
     */
    public AirportListPerformanceResponse getAirportListPerformance(LocalDate from, LocalDate to) {
        dateRangeValidator.validateInclusiveRange(from, to);

        List<Turn> turns = turnRepository.findByArrivalDateBetween(from, to);
        AirportListPerformanceResponse response = performanceMapper.toAirportListPerformanceResponse(
                from,
                to,
                performanceAggregator.summarizeByAirport(turns));
        log.info(
                "Airport list performance from={} to={} turns={} airports={}",
                from,
                to,
                turns.size(),
                response.airports().size());
        return response;
    }

    /**
     * Returns KPI summary and turn/operation detail for one airport in the inclusive date range.
     * Airport codes are matched case-insensitively. Unknown airports are rejected.
     *
     * @param airportCode airport IATA code
     * @param from        inclusive start date
     * @param to          inclusive end date
     * @return performance response for the requested airport
     */
    public AirportDetailPerformanceResponse getAirportDetailPerformance(
            String airportCode,
            LocalDate from,
            LocalDate to) {
        dateRangeValidator.validateInclusiveRange(from, to);
        String code = airportCode.toUpperCase(Locale.ROOT);

        if (!turnRepository.isKnownAirport(code)) {
            log.warn("Rejected detail performance for unknown airport code={}", code);
            throw new UnknownAirportException("Unknown airport code: " + code);
        }

        List<Turn> turns = turnRepository.findByAirportCodeAndArrivalDateBetween(code, from, to);
        AirportPerformanceSummary summary = performanceAggregator.summarizeAirport(code, turns);
        AirportDetailPerformanceResponse response =
                performanceMapper.toAirportDetailPerformanceResponse(from, to, summary, turns);
        log.info(
                "Airport detail performance airport={} from={} to={} turns={}",
                code,
                from,
                to,
                turns.size());
        return response;
    }
}
