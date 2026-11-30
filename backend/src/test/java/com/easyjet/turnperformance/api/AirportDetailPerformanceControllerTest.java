package com.easyjet.turnperformance.api;

import com.easyjet.turnperformance.api.dto.AirportDetailPerformanceResponse;
import com.easyjet.turnperformance.api.dto.DailyPerformanceDto;
import com.easyjet.turnperformance.api.dto.OperationDto;
import com.easyjet.turnperformance.api.dto.TurnDto;
import com.easyjet.turnperformance.api.error.ApiErrorResponse;
import com.easyjet.turnperformance.api.exception.GlobalExceptionHandler;
import com.easyjet.turnperformance.api.exception.InvalidDateRangeException;
import com.easyjet.turnperformance.api.exception.UnknownAirportException;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AirportController.class)
@Import(GlobalExceptionHandler.class)
class AirportDetailPerformanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper objectMapper;

    @MockitoBean
    private SlaService slaService;

    @MockitoBean
    private TurnQueryService turnQueryService;

    @Test
    void getAirportDetailPerformanceReturnsContractShape() throws Exception {
        AirportDetailPerformanceResponse expected = new AirportDetailPerformanceResponse(
                "LGW",
                "2026-08-03",
                "2026-08-09",
                1,
                34.0,
                1,
                0,
                100.0,
                List.of(new DailyPerformanceDto("2026-08-03", 1, 34.0, 100.0)),
                List.of(new TurnDto(
                        "EZY8101",
                        "2026-08-03T06:02:00",
                        "2026-08-03T06:36:00",
                        34,
                        40,
                        true,
                        List.of(new OperationDto(
                                "aircraftUnloading",
                                "2026-08-03T06:04:00",
                                "2026-08-03T06:10:00",
                                6)))));

        when(turnQueryService.getAirportDetailPerformance(
                "LGW",
                LocalDate.parse("2026-08-03"),
                LocalDate.parse("2026-08-09"))).thenReturn(expected);

        String body = mockMvc.perform(get("/api/airports/LGW/performance")
                        .param("from", "2026-08-03")
                        .param("to", "2026-08-09"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        AirportDetailPerformanceResponse actual = objectMapper.readValue(body, AirportDetailPerformanceResponse.class);
        assertEquals(expected, actual);
    }

    @Test
    void getAirportDetailPerformanceReturnsNotFoundForUnknownAirport() throws Exception {
        when(turnQueryService.getAirportDetailPerformance(
                "XXX",
                LocalDate.parse("2026-08-03"),
                LocalDate.parse("2026-08-09")))
                .thenThrow(new UnknownAirportException("Unknown airport code: XXX"));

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
        assertTrue(error.message().contains("from"));
    }

    @Test
    void getAirportDetailPerformanceReturnsBadRequestWhenFromMissing() throws Exception {
        mockMvc.perform(get("/api/airports/LGW/performance").param("to", "2026-08-09"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAirportDetailPerformanceReturnsBadRequestWhenFromIsAfterTo() throws Exception {
        when(turnQueryService.getAirportDetailPerformance(
                "LGW",
                LocalDate.parse("2026-08-09"),
                LocalDate.parse("2026-08-03")))
                .thenThrow(new InvalidDateRangeException("'from' must be on or before 'to'"));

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
