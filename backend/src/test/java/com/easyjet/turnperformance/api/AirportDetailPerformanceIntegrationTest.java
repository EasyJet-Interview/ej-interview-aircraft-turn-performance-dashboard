package com.easyjet.turnperformance.api;

import com.easyjet.turnperformance.api.dto.AirportDetailPerformanceResponse;
import com.easyjet.turnperformance.api.dto.TurnDto;
import com.easyjet.turnperformance.api.error.ApiErrorResponse;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Full-stack airport detail performance: events → reconstruct → aggregate → API.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "app.data.slas-path=src/test/resources/fixtures/airport-slas.md",
        "app.data.events-path=src/test/resources/fixtures/sample-turn-events.json"
})
class AirportDetailPerformanceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper objectMapper;

    @Test
    void getAirportDetailPerformanceReturnsTurnsAndOperationsForLgw() throws Exception {
        String body = mockMvc.perform(get("/api/airports/LGW/performance")
                        .param("from", "2026-08-03")
                        .param("to", "2026-08-04"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        AirportDetailPerformanceResponse actual = objectMapper.readValue(body, AirportDetailPerformanceResponse.class);

        assertEquals("LGW", actual.airportCode());
        assertEquals("2026-08-03", actual.from());
        assertEquals("2026-08-04", actual.to());
        assertEquals(1, actual.turnCount());
        assertEquals(34.0, actual.averageTurnMinutes());
        assertEquals(1, actual.turnsMeetingSla());
        assertEquals(0, actual.turnsMissingSla());
        assertEquals(100.0, actual.slaCompliancePercentage());
        assertEquals(1, actual.dailyPerformance().size());
        assertEquals(1, actual.turns().size());

        TurnDto turn = actual.turns().get(0);
        assertEquals("EZY8101", turn.flightNumber());
        assertEquals("2026-08-03T06:02:00", turn.arrivalDateTime());
        assertEquals("2026-08-03T06:36:00", turn.departureDateTime());
        assertEquals(34, turn.totalTurnMinutes());
        assertEquals(40, turn.slaTargetMinutes());
        assertTrue(turn.metSla());
        assertEquals(4, turn.operations().size());
        assertEquals("aircraftUnloading", turn.operations().get(0).eventType());
        assertEquals(6, turn.operations().get(0).durationMinutes());
    }

    @Test
    void getAirportDetailPerformanceNormalizesAirportCodeCase() throws Exception {
        String body = mockMvc.perform(get("/api/airports/lgw/performance")
                        .param("from", "2026-08-03")
                        .param("to", "2026-08-03"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        AirportDetailPerformanceResponse actual = objectMapper.readValue(body, AirportDetailPerformanceResponse.class);
        assertEquals("LGW", actual.airportCode());
        assertEquals(1, actual.turnCount());
    }

    @Test
    void getAirportDetailPerformanceReturnsEmptyTurnsWhenNoDataInRange() throws Exception {
        String body = mockMvc.perform(get("/api/airports/LGW/performance")
                        .param("from", "2026-01-01")
                        .param("to", "2026-01-02"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        AirportDetailPerformanceResponse actual = objectMapper.readValue(body, AirportDetailPerformanceResponse.class);

        assertEquals("LGW", actual.airportCode());
        assertEquals(0, actual.turnCount());
        assertEquals(0.0, actual.averageTurnMinutes());
        assertTrue(actual.dailyPerformance().isEmpty());
        assertTrue(actual.turns().isEmpty());
    }

    @Test
    void getAirportDetailPerformanceReturnsNotFoundForUnknownAirport() throws Exception {
        String body = mockMvc.perform(get("/api/airports/XXX/performance")
                        .param("from", "2026-08-03")
                        .param("to", "2026-08-09"))
                .andExpect(status().isNotFound())
                .andReturn()
                .getResponse()
                .getContentAsString();

        ApiErrorResponse error = objectMapper.readValue(body, ApiErrorResponse.class);
        assertEquals(404, error.status());
        assertEquals("/api/airports/XXX/performance", error.path());
        assertTrue(error.message().contains("XXX"));
    }

    @Test
    void getAirportDetailPerformanceReturnsBadRequestForInvalidDate() throws Exception {
        String body = mockMvc.perform(get("/api/airports/LGW/performance")
                        .param("from", "bad")
                        .param("to", "2026-08-09"))
                .andExpect(status().isBadRequest())
                .andReturn()
                .getResponse()
                .getContentAsString();

        ApiErrorResponse error = objectMapper.readValue(body, ApiErrorResponse.class);
        assertEquals(400, error.status());
        assertEquals("/api/airports/LGW/performance", error.path());
    }

    @Test
    void getAirportDetailPerformanceReturnsBadRequestWhenFromIsAfterTo() throws Exception {
        String body = mockMvc.perform(get("/api/airports/LGW/performance")
                        .param("from", "2026-08-09")
                        .param("to", "2026-08-03"))
                .andExpect(status().isBadRequest())
                .andReturn()
                .getResponse()
                .getContentAsString();

        ApiErrorResponse error = objectMapper.readValue(body, ApiErrorResponse.class);
        assertEquals(400, error.status());
        assertEquals("/api/airports/LGW/performance", error.path());
    }
}
