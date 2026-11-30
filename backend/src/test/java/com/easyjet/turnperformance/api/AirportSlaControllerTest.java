package com.easyjet.turnperformance.api;

import com.easyjet.turnperformance.api.dto.AirportSlaResponse;
import com.easyjet.turnperformance.service.SlaService;
import com.easyjet.turnperformance.service.TurnQueryService;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AirportController.class)
class AirportSlaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper objectMapper;

    @MockitoBean
    private SlaService slaService;

    @MockitoBean
    private TurnQueryService turnQueryService;

    @Test
    void getAirportSlasReturnsContractShape() throws Exception {
        when(slaService.getAllAirportSlas()).thenReturn(List.of(
                new AirportSlaResponse("LGW", 40),
                new AirportSlaResponse("LTN", 35),
                new AirportSlaResponse("MAN", 42),
                new AirportSlaResponse("BRS", 38),
                new AirportSlaResponse("AMS", 45)));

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

    @Test
    void getAirportSlasReturnsEmptyArrayWhenNoSlas() throws Exception {
        when(slaService.getAllAirportSlas()).thenReturn(List.of());

        String body = mockMvc.perform(get("/api/airports/slas"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        List<AirportSlaResponse> actual = objectMapper.readValue(
                body, new TypeReference<>() {});

        assertEquals(List.of(), actual);
    }
}
