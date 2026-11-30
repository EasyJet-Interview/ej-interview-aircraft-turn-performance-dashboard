package com.easyjet.turnperformance.domain;

import java.time.LocalDate;

/**
 * Unique key for one aircraft turn within a local day.
 */
public record TurnKey(String flightNumber, String airportCode, LocalDate arrivalDate) {
}
