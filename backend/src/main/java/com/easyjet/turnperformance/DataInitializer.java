package com.easyjet.turnperformance;

import com.easyjet.turnperformance.repository.AirportSlaRepository;
import com.easyjet.turnperformance.repository.TurnRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Loads file-backed repositories at application startup.
 */
@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final AirportSlaRepository airportSlaRepository;
    private final TurnRepository turnRepository;

    public DataInitializer(AirportSlaRepository airportSlaRepository, TurnRepository turnRepository) {
        this.airportSlaRepository = airportSlaRepository;
        this.turnRepository = turnRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        log.info("Starting in-memory data load");
        airportSlaRepository.load();
        turnRepository.load();
        log.info(
                "Startup data ready: {} SLAs, {} turns",
                airportSlaRepository.getAllAirportSlas().size(),
                turnRepository.getAllTurns().size());
    }
}
