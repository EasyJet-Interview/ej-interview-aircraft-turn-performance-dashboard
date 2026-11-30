package com.easyjet.turnperformance.parser;

import com.easyjet.turnperformance.domain.TurnEvent;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

/**
 * Deserializes turn-events.json into domain events.
 */
public class TurnEventJsonParser {

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    public List<TurnEvent> parse(String json) {
        try {
            return jsonMapper.readValue(json, new TypeReference<List<TurnEvent>>() {});
        } catch (RuntimeException ex) {
            throw new IllegalStateException("Failed to parse turn events JSON", ex);
        }
    }
}
