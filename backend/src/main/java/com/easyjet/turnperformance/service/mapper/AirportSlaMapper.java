package com.easyjet.turnperformance.service.mapper;

import com.easyjet.turnperformance.api.dto.AirportSlaResponse;
import com.easyjet.turnperformance.domain.AirportSla;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Maps airport SLA domain models to API response DTOs.
 */
@Component
public class AirportSlaMapper {

    /**
     * Maps a list of SLAs to API responses.
     *
     * @param slas domain SLA definitions
     * @return SLA response DTOs
     */
    public List<AirportSlaResponse> toResponseList(List<AirportSla> slas) {
        return slas.stream().map(this::toResponse).toList();
    }

    /**
     * Maps one SLA to an API response.
     *
     * @param sla domain SLA definition
     * @return SLA response DTO
     */
    public AirportSlaResponse toResponse(AirportSla sla) {
        return new AirportSlaResponse(sla.airportCode(), sla.targetTurnMinutes());
    }
}
