package com.easyjet.turnperformance.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record Turn(
        String flightNumber,
        String airportCode,
        LocalDateTime arrivalDateTime,
        LocalDateTime departureDateTime,
        long totalTurnMinutes,
        int slaTargetMinutes,
        boolean metSla,
        List<Operation> operations) {

    public LocalDate arrivalDate() {
        return arrivalDateTime.toLocalDate();
    }
}
