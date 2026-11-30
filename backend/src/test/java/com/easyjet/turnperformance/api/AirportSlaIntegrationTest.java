package com.easyjet.turnperformance.api;

import com.easyjet.turnperformance.api.dto.AirportSlaResponse;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Full-stack SLA flow: DataInitializer → repository → service → controller.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "app.data.slas-path=src/test/resources/fixtures/airport-slas.md",
        "app.data.events-path=src/test/resources/fixtures/sample-turn-events.json"
})
class AirportSlaIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper objectMapper;

    @Test
    void getAirportSlasReturnsAllFiveDefinitionsFromMarkdown() throws Exception {
        String body = mockMvc.perform(get("/api/airports/slas"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        List<AirportSlaResponse> actual = objectMapper.readValue(
                body, new TypeReference<>() {});

        assertEquals(List.of(
                new AirportSlaResponse("LGW", 40),
                new AirportSlaResponse("LTN", 35),
                new AirportSlaResponse("MAN", 42),
                new AirportSlaResponse("BRS", 38),
                new AirportSlaResponse("AMS", 45)
        ), actual);
    }
}
