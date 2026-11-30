package com.easyjet.turnperformance.api.dto;

/**
 * JSON shape for GET /api/airports/slas (per docs/api-contract.md).
 */
public record AirportSlaResponse(String airportCode, int targetTurnMinutes) {
}
