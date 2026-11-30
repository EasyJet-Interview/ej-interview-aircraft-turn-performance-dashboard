package com.easyjet.turnperformance;

import com.easyjet.turnperformance.repository.AirportSlaRepository;
import com.easyjet.turnperformance.repository.TurnRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DataInitializerTest {

    @Mock
    private AirportSlaRepository airportSlaRepository;

    @Mock
    private TurnRepository turnRepository;

    @InjectMocks
    private DataInitializer dataInitializer;

    @Test
    void runLoadsSlasAndTurns() {
        when(airportSlaRepository.getAllAirportSlas()).thenReturn(List.of());
        when(turnRepository.getAllTurns()).thenReturn(List.of());

        dataInitializer.run(new DefaultApplicationArguments());

        verify(airportSlaRepository).load();
        verify(airportSlaRepository).getAllAirportSlas();
        verify(turnRepository).load();
        verify(turnRepository).getAllTurns();
    }
}
