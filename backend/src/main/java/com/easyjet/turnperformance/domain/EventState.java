package com.easyjet.turnperformance.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

public enum EventState {
    STARTED("STARTED"),
    COMPLETED("COMPLETED");

    private final String wireValue;

    EventState(String wireValue) {
        this.wireValue = wireValue;
    }

    @JsonValue
    public String wireValue() {
        return wireValue;
    }

    @JsonCreator
    public static EventState fromWireValue(String value) {
        return Arrays.stream(values())
                .filter(state -> state.wireValue.equals(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown state: " + value));
    }
}
