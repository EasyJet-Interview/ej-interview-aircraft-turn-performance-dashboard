package com.easyjet.turnperformance.domain;

import java.time.LocalDateTime;

public record TurnEvent(
        String eventId,
        String flightNumber,
        String airportCode,
        EventType eventType,
        EventState state,
        LocalDateTime eventDateTime) {
}
