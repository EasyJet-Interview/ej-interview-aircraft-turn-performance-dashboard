package com.easyjet.turnperformance.repository;

import com.easyjet.turnperformance.config.DataPathProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AirportSlaRepositoryTest {

    private DataPathProperties properties;
    private AirportSlaRepository repository;

    @BeforeEach
    void setUp() {
        properties = new DataPathProperties();
        repository = new AirportSlaRepository(properties);
    }

    @Test
    void loadReadsConfiguredMarkdownFileAndIndexesByCode() {
        properties.setSlasPath("src/test/resources/fixtures/airport-slas.md");

        repository.load();

        assertEquals(5, repository.getAllAirportSlas().size());
        assertTrue(repository.existsByCode("LGW"));
        assertEquals(40, repository.findByCode("LGW").orElseThrow().targetTurnMinutes());
        assertTrue(repository.existsByCode("AMS"));
        assertEquals(45, repository.findByCode("AMS").orElseThrow().targetTurnMinutes());
    }

    @Test
    void findByCodeReturnsEmptyForUnknownAirport() {
        properties.setSlasPath("src/test/resources/fixtures/airport-slas.md");
        repository.load();

        assertTrue(repository.findByCode("XXX").isEmpty());
        assertFalse(repository.existsByCode("XXX"));
    }

    @Test
    void loadFailsWhenFileIsMissing(@TempDir Path tempDir) {
        properties.setSlasPath(tempDir.resolve("missing-slas.md").toString());

        IllegalStateException error = assertThrows(IllegalStateException.class, repository::load);
        assertTrue(error.getMessage().contains("Failed to read SLA file"));
    }
}
