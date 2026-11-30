package com.easyjet.turnperformance.service;

import com.easyjet.turnperformance.api.dto.AirportSlaResponse;
import com.easyjet.turnperformance.repository.AirportSlaRepository;
import com.easyjet.turnperformance.service.mapper.AirportSlaMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Provides airport SLA definitions for the API.
 *
 * <p>Loads SLAs from the repository and maps them to response DTOs.
 */
@Service
public class SlaService {

    private final AirportSlaRepository airportSlaRepository;
    private final AirportSlaMapper airportSlaMapper;

    public SlaService(AirportSlaRepository airportSlaRepository, AirportSlaMapper airportSlaMapper) {
        this.airportSlaRepository = airportSlaRepository;
        this.airportSlaMapper = airportSlaMapper;
    }

    /**
     * Returns all configured airport SLA targets.
     *
     * @return SLA responses for every known airport
     */
    public List<AirportSlaResponse> getAllAirportSlas() {
        return airportSlaMapper.toResponseList(airportSlaRepository.getAllAirportSlas());
    }
}
