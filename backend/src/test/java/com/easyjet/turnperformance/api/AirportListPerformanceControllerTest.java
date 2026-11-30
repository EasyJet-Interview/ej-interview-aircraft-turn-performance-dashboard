package com.easyjet.turnperformance.api;

import com.easyjet.turnperformance.api.dto.AirportListPerformanceResponse;
import com.easyjet.turnperformance.api.dto.AirportSummaryDto;
import com.easyjet.turnperformance.api.dto.DailyPerformanceDto;
import com.easyjet.turnperformance.api.exception.GlobalExceptionHandler;
import com.easyjet.turnperformance.service.SlaService;
import com.easyjet.turnperformance.service.TurnQueryService;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AirportController.class)
@Import(GlobalExceptionHandler.class)
class AirportListPerformanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper objectMapper;

    @MockitoBean
    private SlaService slaService;

    @MockitoBean
    private TurnQueryService turnQueryService;

    @Test
    void getAirportListPerformanceReturnsContractShape() throws Exception {
        AirportListPerformanceResponse expected = new AirportListPerformanceResponse(
                "2026-08-03",
                "2026-08-09",
                List.of(new AirportSummaryDto(
                        "LGW",
                        2,
                        40.0,
                        1,
                        1,
                        50.0,
                        List.of(new DailyPerformanceDto("2026-08-03", 2, 40.0, 50.0)))));

        when(turnQueryService.getAirportListPerformance(
                LocalDate.parse("2026-08-03"),
                LocalDate.parse("2026-08-09"))).thenReturn(expected);

        String body = mockMvc.perform(get("/api/airports/performance")
                        .param("from", "2026-08-03")
                        .param("to", "2026-08-09"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        AirportListPerformanceResponse actual = objectMapper.readValue(body, AirportListPerformanceResponse.class);
        assertEquals(expected, actual);
    }

    @Test
    void getAirportListPerformanceReturnsBadRequestForInvalidDate() throws Exception {
        mockMvc.perform(get("/api/airports/performance")
                        .param("from", "bad")
                        .param("to", "2026-08-09"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAirportListPerformanceReturnsBadRequestWhenFromMissing() throws Exception {
        mockMvc.perform(get("/api/airports/performance").param("to", "2026-08-09"))
                .andExpect(status().isBadRequest());
    }
}
