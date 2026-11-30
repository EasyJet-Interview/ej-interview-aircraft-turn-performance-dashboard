package com.easyjet.turnperformance.service;

import com.easyjet.turnperformance.api.dto.AirportSlaResponse;
import com.easyjet.turnperformance.domain.AirportSla;
import com.easyjet.turnperformance.repository.AirportSlaRepository;
import com.easyjet.turnperformance.service.mapper.AirportSlaMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SlaServiceTest {

    @Mock
    private AirportSlaRepository airportSlaRepository;

    private SlaService slaService;

    @BeforeEach
    void setUp() {
        slaService = new SlaService(airportSlaRepository, new AirportSlaMapper());
    }

    @Test
    void getAllAirportSlasMapsRepositoryResultsToDtos() {
        when(airportSlaRepository.getAllAirportSlas()).thenReturn(List.of(
                new AirportSla("LGW", 40),
                new AirportSla("LTN", 35)));

        List<AirportSlaResponse> actual = slaService.getAllAirportSlas();

        assertEquals(List.of(
                new AirportSlaResponse("LGW", 40),
                new AirportSlaResponse("LTN", 35)
        ), actual);
        verify(airportSlaRepository).getAllAirportSlas();
    }
}
