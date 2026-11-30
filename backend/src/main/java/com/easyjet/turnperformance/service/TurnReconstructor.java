package com.easyjet.turnperformance.service;

import com.easyjet.turnperformance.domain.AirportSla;
import com.easyjet.turnperformance.domain.EventState;
import com.easyjet.turnperformance.domain.EventType;
import com.easyjet.turnperformance.domain.Operation;
import com.easyjet.turnperformance.domain.Turn;
import com.easyjet.turnperformance.domain.TurnEvent;
import com.easyjet.turnperformance.domain.TurnKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Reconstructs complete {@link Turn} aggregates from raw lifecycle events.
 *
 * <p>A turn is identified by flight number, airport, and local calendar date.
 * Incomplete turns (missing arrival or departure) are skipped.
 */
@Component
public class TurnReconstructor {

    private static final Logger log = LoggerFactory.getLogger(TurnReconstructor.class);

    private static final List<EventType> OPERATION_ORDER = List.of(
            EventType.AIRCRAFT_UNLOADING,
            EventType.AIRCRAFT_CLEANING,
            EventType.AIRCRAFT_LOADING,
            EventType.DEPARTURE_PREPARATION);

    private final TurnCalculator turnCalculator;

    public TurnReconstructor(TurnCalculator turnCalculator) {
        this.turnCalculator = turnCalculator;
    }

    /**
     * Groups events into turns, attaches SLA targets, and returns complete turns only.
     *
     * @param events     raw turn lifecycle events
     * @param slasByCode airport code to SLA mapping
     * @return immutable list of complete turns, sorted by airport and arrival time
     */
    public List<Turn> reconstruct(List<TurnEvent> events, Map<String, AirportSla> slasByCode) {
        Map<TurnKey, List<TurnEvent>> grouped = new LinkedHashMap<>();
        for (TurnEvent event : events) {
            TurnKey key = new TurnKey(
                    event.flightNumber(),
                    event.airportCode(),
                    event.eventDateTime().toLocalDate());
            grouped.computeIfAbsent(key, ignored -> new ArrayList<>()).add(event);
        }

        List<Turn> turns = new ArrayList<>();
        int skipped = 0;
        for (Map.Entry<TurnKey, List<TurnEvent>> entry : grouped.entrySet()) {
            Optional<Turn> turn = buildTurn(entry.getKey(), entry.getValue(), slasByCode);
            if (turn.isPresent()) {
                turns.add(turn.get());
            } else {
                skipped++;
            }
        }
        turns.sort(Comparator
                .comparing(Turn::airportCode)
                .thenComparing(Turn::arrivalDateTime)
                .thenComparing(Turn::flightNumber));
        log.info(
                "Reconstructed {} complete turns from {} event groups ({} skipped)",
                turns.size(),
                grouped.size(),
                skipped);
        return List.copyOf(turns);
    }

    private Optional<Turn> buildTurn(TurnKey key, List<TurnEvent> events, Map<String, AirportSla> slasByCode) {
        AirportSla sla = slasByCode.get(key.airportCode());
        if (sla == null) {
            log.debug("Skipping turn {} — unknown airport SLA", key);
            return Optional.empty();
        }

        Optional<LocalDateTime> arrival = findMilestone(events, EventType.AIRCRAFT_ARRIVAL);
        Optional<LocalDateTime> departure = findMilestone(events, EventType.AIRCRAFT_DEPARTURE);
        if (arrival.isEmpty() || departure.isEmpty()) {
            log.debug("Skipping incomplete turn {} — missing arrival or departure", key);
            return Optional.empty();
        }

        List<Operation> operations = new ArrayList<>();
        for (EventType operationType : OPERATION_ORDER) {
            buildOperation(events, operationType).ifPresent(operations::add);
        }

        long totalMinutes = turnCalculator.minutesBetween(arrival.get(), departure.get());
        boolean metSla = turnCalculator.metSla(totalMinutes, sla.targetTurnMinutes());

        return Optional.of(new Turn(
                key.flightNumber(),
                key.airportCode(),
                arrival.get(),
                departure.get(),
                totalMinutes,
                sla.targetTurnMinutes(),
                metSla,
                List.copyOf(operations)));
    }

    private Optional<LocalDateTime> findMilestone(List<TurnEvent> events, EventType type) {
        return findTimestamp(events, type, EventState.COMPLETED);
    }

    private Optional<Operation> buildOperation(List<TurnEvent> events, EventType type) {
        Optional<LocalDateTime> startedAt = findTimestamp(events, type, EventState.STARTED);
        Optional<LocalDateTime> completedAt = findTimestamp(events, type, EventState.COMPLETED);
        if (startedAt.isEmpty() || completedAt.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(new Operation(
                type,
                startedAt.get(),
                completedAt.get(),
                turnCalculator.minutesBetween(startedAt.get(), completedAt.get())));
    }

    private Optional<LocalDateTime> findTimestamp(List<TurnEvent> events, EventType type, EventState state) {
        return events.stream()
                .filter(event -> event.eventType() == type && event.state() == state)
                .map(TurnEvent::eventDateTime)
                .findFirst();
    }
}
