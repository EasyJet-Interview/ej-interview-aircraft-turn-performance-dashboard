package com.easyjet.turnperformance.service;

import com.easyjet.turnperformance.domain.AirportPerformanceSummary;
import com.easyjet.turnperformance.domain.DailyPerformanceSummary;
import com.easyjet.turnperformance.domain.Turn;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Aggregates reconstructed turns into airport and daily performance KPIs.
 *
 * <p>Used by both the list and detail performance endpoints.
 */
@Component
public class PerformanceAggregator {

    /**
     * Groups turns by airport and builds a summary for each, sorted by airport code.
     *
     * @param turns turns across one or more airports
     * @return one summary per airport present in {@code turns}
     */
    public List<AirportPerformanceSummary> summarizeByAirport(List<Turn> turns) {
        Map<String, List<Turn>> turnsByAirport = new LinkedHashMap<>();
        for (Turn turn : turns) {
            turnsByAirport
                    .computeIfAbsent(turn.airportCode(), ignored -> new ArrayList<>())
                    .add(turn);
        }

        List<String> airportCodes = new ArrayList<>(turnsByAirport.keySet());
        airportCodes.sort(String::compareTo);

        List<AirportPerformanceSummary> summaries = new ArrayList<>();
        for (String airportCode : airportCodes) {
            summaries.add(summarizeAirport(airportCode, turnsByAirport.get(airportCode)));
        }
        return List.copyOf(summaries);
    }

    /**
     * Builds KPI summary and daily breakdown for a single airport.
     *
     * @param airportCode airport IATA code
     * @param turns       turns for that airport
     * @return summary with zeros when {@code turns} is empty
     */
    public AirportPerformanceSummary summarizeAirport(String airportCode, List<Turn> turns) {
        int turnCount = turns.size();
        if (turnCount == 0) {
            return emptySummary(airportCode);
        }

        int turnsMeetingSla = (int) turns.stream().filter(Turn::metSla).count();
        double averageTurnMinutes = turns.stream()
                .mapToLong(Turn::totalTurnMinutes)
                .average()
                .orElse(0.0);
        double slaCompliancePercentage = (turnsMeetingSla * 100.0) / turnCount;

        return new AirportPerformanceSummary(
                airportCode,
                turnCount,
                averageTurnMinutes,
                turnsMeetingSla,
                turnCount - turnsMeetingSla,
                slaCompliancePercentage,
                buildDailyPerformance(turns));
    }

    private AirportPerformanceSummary emptySummary(String airportCode) {
        return new AirportPerformanceSummary(airportCode, 0, 0.0, 0, 0, 0.0, List.of());
    }

    private List<DailyPerformanceSummary> buildDailyPerformance(List<Turn> turns) {
        Map<LocalDate, List<Turn>> byDate = turns.stream()
                .collect(Collectors.groupingBy(Turn::arrivalDate, LinkedHashMap::new, Collectors.toList()));

        return byDate.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> toDailySummary(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(DailyPerformanceSummary::date))
                .toList();
    }

    private DailyPerformanceSummary toDailySummary(LocalDate date, List<Turn> dayTurns) {
        int turnCount = dayTurns.size();
        double average = dayTurns.stream().mapToLong(Turn::totalTurnMinutes).average().orElse(0.0);
        long meeting = dayTurns.stream().filter(Turn::metSla).count();
        double compliance = turnCount == 0 ? 0.0 : (meeting * 100.0) / turnCount;
        return new DailyPerformanceSummary(date, turnCount, average, compliance);
    }
}
