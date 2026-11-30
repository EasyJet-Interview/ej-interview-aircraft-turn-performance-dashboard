package com.easyjet.turnperformance.service.mapper;

import com.easyjet.turnperformance.api.dto.AirportSlaResponse;
import com.easyjet.turnperformance.domain.AirportSla;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AirportSlaMapperTest {

    private final AirportSlaMapper mapper = new AirportSlaMapper();

    @Test
    void toResponseMapsDomainFields() {
        AirportSla sla = new AirportSla("BRS", 38);

        AirportSlaResponse response = mapper.toResponse(sla);

        assertEquals("BRS", response.airportCode());
        assertEquals(38, response.targetTurnMinutes());
    }

    @Test
    void toResponseListMapsAllItems() {
        List<AirportSlaResponse> responses = mapper.toResponseList(List.of(
                new AirportSla("LGW", 40),
                new AirportSla("LTN", 35)));

        assertEquals(List.of(
                new AirportSlaResponse("LGW", 40),
                new AirportSlaResponse("LTN", 35)
        ), responses);
    }
}
