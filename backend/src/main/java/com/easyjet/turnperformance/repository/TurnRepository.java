package com.easyjet.turnperformance.repository;

import com.easyjet.turnperformance.config.DataPathProperties;
import com.easyjet.turnperformance.domain.Turn;
import com.easyjet.turnperformance.domain.TurnEvent;
import com.easyjet.turnperformance.parser.TurnEventJsonParser;
import com.easyjet.turnperformance.service.TurnReconstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/**
 * File-backed in-memory store for reconstructed aircraft turns.
 *
 * <p>Loads events from JSON at startup, reconstructs turns with SLA targets,
 * and serves date/airport queries from memory.
 */
@Repository
public class TurnRepository {

    private static final Logger log = LoggerFactory.getLogger(TurnRepository.class);

    private final DataPathProperties dataPathProperties;
    private final AirportSlaRepository airportSlaRepository;
    private final TurnReconstructor turnReconstructor;
    private final TurnEventJsonParser parser = new TurnEventJsonParser();

    private List<Turn> turns = List.of();

    public TurnRepository(
            DataPathProperties dataPathProperties,
            AirportSlaRepository airportSlaRepository,
            TurnReconstructor turnReconstructor) {
        this.dataPathProperties = dataPathProperties;
        this.airportSlaRepository = airportSlaRepository;
        this.turnReconstructor = turnReconstructor;
    }

    /**
     * Loads turn events from the configured JSON file and reconstructs turns in memory.
     */
    public synchronized void load() {
        Path path = Path.of(dataPathProperties.getEventsPath()).toAbsolutePath().normalize();
        try {
            List<TurnEvent> events = parser.parse(Files.readString(path));
            this.turns = turnReconstructor.reconstruct(
                    events,
                    airportSlaRepository.getSlasByAirportCode());
            log.info("Loaded {} events from {} → {} reconstructed turns", events.size(), path, turns.size());
        } catch (IOException ex) {
            log.error("Failed to read turn events file: {}", path, ex);
            throw new IllegalStateException("Failed to read turn events file: " + path, ex);
        }
    }

    /**
     * Finds turns whose arrival date falls in the inclusive range.
     *
     * @param from inclusive start date
     * @param to   inclusive end date
     * @return matching turns
     */
    public List<Turn> findByArrivalDateBetween(LocalDate from, LocalDate to) {
        return turns.stream()
                .filter(turn -> isArrivalWithinRange(turn, from, to))
                .toList();
    }

    /**
     * Finds turns for one airport whose arrival date falls in the inclusive range.
     *
     * @param airportCode airport IATA code
     * @param from        inclusive start date
     * @param to          inclusive end date
     * @return matching turns for that airport
     */
    public List<Turn> findByAirportCodeAndArrivalDateBetween(
            String airportCode,
            LocalDate from,
            LocalDate to) {
        return turns.stream()
                .filter(turn -> turn.airportCode().equals(airportCode))
                .filter(turn -> isArrivalWithinRange(turn, from, to))
                .toList();
    }

    /**
     * Checks whether the airport code exists in the SLA set.
     *
     * @param airportCode airport IATA code
     * @return {@code true} when the airport is known
     */
    public boolean isKnownAirport(String airportCode) {
        return airportSlaRepository.existsByCode(airportCode);
    }

    /**
     * Returns all reconstructed turns currently held in memory.
     *
     * @return all turns
     */
    public List<Turn> getAllTurns() {
        return turns;
    }

    private boolean isArrivalWithinRange(Turn turn, LocalDate from, LocalDate to) {
        LocalDate arrivalDate = turn.arrivalDate();
        return !arrivalDate.isBefore(from) && !arrivalDate.isAfter(to);
    }
}
