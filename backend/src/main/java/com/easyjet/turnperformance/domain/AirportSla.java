package com.easyjet.turnperformance.domain;

/**
 * Airport service-level agreement for total turn time.
 */
public record AirportSla(String airportCode, int targetTurnMinutes) {
}
