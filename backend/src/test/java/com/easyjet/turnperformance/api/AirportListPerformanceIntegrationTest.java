package com.easyjet.turnperformance.api;

import com.easyjet.turnperformance.api.dto.AirportSummaryDto;
import com.easyjet.turnperformance.api.dto.AirportListPerformanceResponse;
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
 * Full-stack airports performance: events → reconstruct → aggregate → API.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "app.data.slas-path=src/test/resources/fixtures/airport-slas.md",
        "app.data.events-path=src/test/resources/fixtures/sample-turn-events.json"
})
class AirportListPerformanceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper objectMapper;

    @Test
    void getAirportListPerformanceReturnsAirportsInRange() throws Exception {
        String body = mockMvc.perform(get("/api/airports/performance")
                        .param("from", "2026-08-03")
                        .param("to", "2026-08-04"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        AirportListPerformanceResponse actual = objectMapper.readValue(body, AirportListPerformanceResponse.class);

        assertEquals("2026-08-03", actual.from());
        assertEquals("2026-08-04", actual.to());
        assertEquals(2, actual.airports().size());

        AirportSummaryDto lgw = actual.airports().get(0);
        assertEquals("LGW", lgw.airportCode());
        assertEquals(1, lgw.turnCount());
        assertEquals(34.0, lgw.averageTurnMinutes());
        assertEquals(1, lgw.turnsMeetingSla());
        assertEquals(0, lgw.turnsMissingSla());
        assertEquals(100.0, lgw.slaCompliancePercentage());
        assertEquals(1, lgw.dailyPerformance().size());
        assertEquals("2026-08-03", lgw.dailyPerformance().get(0).date());
        assertEquals(100.0, lgw.dailyPerformance().get(0).slaCompliancePercentage());

        AirportSummaryDto ltn = actual.airports().get(1);
        assertEquals("LTN", ltn.airportCode());
        assertEquals(1, ltn.turnCount());
        assertEquals(40.0, ltn.averageTurnMinutes());
        assertEquals(0, ltn.turnsMeetingSla());
        assertEquals(1, ltn.turnsMissingSla());
        assertEquals(0.0, ltn.slaCompliancePercentage());
        assertEquals(1, ltn.dailyPerformance().size());
        assertEquals("2026-08-04", ltn.dailyPerformance().get(0).date());
    }

    @Test
    void getAirportListPerformanceReturnsSingleDayWhenFromAndToMatch() throws Exception {
        String body = mockMvc.perform(get("/api/airports/performance")
                        .param("from", "2026-08-03")
                        .param("to", "2026-08-03"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        AirportListPerformanceResponse actual = objectMapper.readValue(body, AirportListPerformanceResponse.class);

        assertEquals(1, actual.airports().size());
        assertEquals("LGW", actual.airports().get(0).airportCode());
        assertEquals(1, actual.airports().get(0).turnCount());
    }

    @Test
    void getAirportListPerformanceReturnsEmptyAirportsForRangeWithNoTurns() throws Exception {
        String body = mockMvc.perform(get("/api/airports/performance")
                        .param("from", "2026-01-01")
                        .param("to", "2026-01-02"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        AirportListPerformanceResponse actual = objectMapper.readValue(body, AirportListPerformanceResponse.class);

        assertEquals("2026-01-01", actual.from());
        assertEquals("2026-01-02", actual.to());
        assertTrue(actual.airports().isEmpty());
    }

    @Test
    void getAirportListPerformanceReturnsBadRequestForInvalidDate() throws Exception {
        String body = mockMvc.perform(get("/api/airports/performance")
                        .param("from", "bad")
                        .param("to", "2026-08-09"))
                .andExpect(status().isBadRequest())
                .andReturn()
                .getResponse()
                .getContentAsString();

        ApiErrorResponse error = objectMapper.readValue(body, ApiErrorResponse.class);
        assertEquals(400, error.status());
        assertEquals("/api/airports/performance", error.path());
    }

    @Test
    void getAirportListPerformanceReturnsBadRequestWhenFromIsAfterTo() throws Exception {
        String body = mockMvc.perform(get("/api/airports/performance")
                        .param("from", "2026-08-09")
                        .param("to", "2026-08-03"))
                .andExpect(status().isBadRequest())
                .andReturn()
                .getResponse()
                .getContentAsString();

        ApiErrorResponse error = objectMapper.readValue(body, ApiErrorResponse.class);
        assertEquals(400, error.status());
        assertEquals("/api/airports/performance", error.path());
    }
}
