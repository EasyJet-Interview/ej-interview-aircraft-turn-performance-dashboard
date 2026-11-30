package com.easyjet.turnperformance.api.dto;

import java.util.List;

public record TurnDto(
        String flightNumber,
        String arrivalDateTime,
        String departureDateTime,
        long totalTurnMinutes,
        int slaTargetMinutes,
        boolean metSla,
        List<OperationDto> operations) {
}
