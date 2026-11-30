package com.easyjet.turnperformance.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

public enum EventType {
    AIRCRAFT_ARRIVAL("aircraftArrival"),
    AIRCRAFT_UNLOADING("aircraftUnloading"),
    AIRCRAFT_CLEANING("aircraftCleaning"),
    AIRCRAFT_LOADING("aircraftLoading"),
    DEPARTURE_PREPARATION("departurePreparation"),
    AIRCRAFT_DEPARTURE("aircraftDeparture");

    private final String wireValue;

    EventType(String wireValue) {
        this.wireValue = wireValue;
    }

    @JsonValue
    public String wireValue() {
        return wireValue;
    }

    @JsonCreator
    public static EventType fromWireValue(String value) {
        return Arrays.stream(values())
                .filter(type -> type.wireValue.equals(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown eventType: " + value));
    }

    public boolean isTimedOperation() {
        return this == AIRCRAFT_UNLOADING
                || this == AIRCRAFT_CLEANING
                || this == AIRCRAFT_LOADING
                || this == DEPARTURE_PREPARATION;
    }
}
