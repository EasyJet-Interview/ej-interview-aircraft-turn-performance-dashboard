package com.easyjet.turnperformance.repository;

import com.easyjet.turnperformance.config.DataPathProperties;
import com.easyjet.turnperformance.domain.AirportSla;
import com.easyjet.turnperformance.parser.SlaMarkdownParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * File-backed in-memory store for airport SLA definitions.
 *
 * <p>Loads SLAs once from markdown at startup and serves lookups from memory.
 */
@Repository
public class AirportSlaRepository {

    private static final Logger log = LoggerFactory.getLogger(AirportSlaRepository.class);

    private final DataPathProperties dataPathProperties;
    private final SlaMarkdownParser parser = new SlaMarkdownParser();

    private List<AirportSla> slas = List.of();
    private Map<String, AirportSla> slasByAirportCode = Map.of();

    public AirportSlaRepository(DataPathProperties dataPathProperties) {
        this.dataPathProperties = dataPathProperties;
    }

    /**
     * Loads SLAs from the configured markdown file into memory.
     */
    public synchronized void load() {
        Path path = Path.of(dataPathProperties.getSlasPath()).toAbsolutePath().normalize();
        try {
            String markdown = Files.readString(path);
            cacheSlas(parser.parse(markdown));
            log.info("Loaded {} airport SLAs from {}", slas.size(), path);
        } catch (IOException ex) {
            log.error("Failed to read SLA file: {}", path, ex);
            throw new IllegalStateException("Failed to read SLA file: " + path, ex);
        }
    }

    /**
     * Returns all loaded airport SLAs.
     *
     * @return immutable list of SLA definitions
     */
    public List<AirportSla> getAllAirportSlas() {
        return slas;
    }

    /**
     * Returns a map of airport code to SLA for fast lookup.
     *
     * @return immutable map keyed by airport code
     */
    public Map<String, AirportSla> getSlasByAirportCode() {
        return slasByAirportCode;
    }

    /**
     * Finds an SLA by airport code.
     *
     * @param airportCode airport IATA code
     * @return SLA if present
     */
    public Optional<AirportSla> findByCode(String airportCode) {
        return Optional.ofNullable(slasByAirportCode.get(airportCode));
    }

    /**
     * Checks whether an airport code exists in the loaded SLA set.
     *
     * @param airportCode airport IATA code
     * @return {@code true} when the airport is known
     */
    public boolean existsByCode(String airportCode) {
        return slasByAirportCode.containsKey(airportCode);
    }

    private void cacheSlas(List<AirportSla> airportSlas) {
        this.slas = List.copyOf(airportSlas);
        Map<String, AirportSla> byCode = new LinkedHashMap<>();
        for (AirportSla sla : this.slas) {
            byCode.put(sla.airportCode(), sla);
        }
        this.slasByAirportCode = Collections.unmodifiableMap(byCode);
    }
}
