package com.easyjet.turnperformance.service;

import com.easyjet.turnperformance.domain.AirportSla;
import com.easyjet.turnperformance.domain.EventState;
import com.easyjet.turnperformance.domain.EventType;
import com.easyjet.turnperformance.domain.Turn;
import com.easyjet.turnperformance.domain.TurnEvent;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TurnReconstructorTest {

    private final TurnReconstructor reconstructor = new TurnReconstructor(new TurnCalculator());

    @Test
    void reconstructBuildsCompleteTurnWithOperationsAndSla() {
        List<TurnEvent> events = List.of(
                event("1", "EZY8101", "LGW", EventType.AIRCRAFT_ARRIVAL, EventState.COMPLETED, "2026-08-03T06:02:00"),
                event("2", "EZY8101", "LGW", EventType.AIRCRAFT_UNLOADING, EventState.STARTED, "2026-08-03T06:04:00"),
                event("3", "EZY8101", "LGW", EventType.AIRCRAFT_UNLOADING, EventState.COMPLETED, "2026-08-03T06:10:00"),
                event("4", "EZY8101", "LGW", EventType.AIRCRAFT_CLEANING, EventState.STARTED, "2026-08-03T06:11:00"),
                event("5", "EZY8101", "LGW", EventType.AIRCRAFT_CLEANING, EventState.COMPLETED, "2026-08-03T06:15:00"),
                event("6", "EZY8101", "LGW", EventType.AIRCRAFT_LOADING, EventState.STARTED, "2026-08-03T06:16:00"),
                event("7", "EZY8101", "LGW", EventType.AIRCRAFT_LOADING, EventState.COMPLETED, "2026-08-03T06:26:00"),
                event("8", "EZY8101", "LGW", EventType.DEPARTURE_PREPARATION, EventState.STARTED, "2026-08-03T06:27:00"),
                event("9", "EZY8101", "LGW", EventType.DEPARTURE_PREPARATION, EventState.COMPLETED, "2026-08-03T06:31:00"),
                event("10", "EZY8101", "LGW", EventType.AIRCRAFT_DEPARTURE, EventState.COMPLETED, "2026-08-03T06:36:00")
        );

        List<Turn> turns = reconstructor.reconstruct(events, Map.of("LGW", new AirportSla("LGW", 40)));

        assertEquals(1, turns.size());
        Turn turn = turns.get(0);
        assertEquals("EZY8101", turn.flightNumber());
        assertEquals(34, turn.totalTurnMinutes());
        assertEquals(40, turn.slaTargetMinutes());
        assertTrue(turn.metSla());
        assertEquals(4, turn.operations().size());
        assertEquals(6, turn.operations().get(0).durationMinutes());
    }

    @Test
    void reconstructSkipsIncompleteTurns() {
        List<TurnEvent> events = List.of(
                event("1", "EZY8101", "LGW", EventType.AIRCRAFT_ARRIVAL, EventState.COMPLETED, "2026-08-03T06:02:00")
        );

        List<Turn> turns = reconstructor.reconstruct(events, Map.of("LGW", new AirportSla("LGW", 40)));

        assertTrue(turns.isEmpty());
    }

    private static TurnEvent event(
            String id,
            String flight,
            String airport,
            EventType type,
            EventState state,
            String dateTime) {
        return new TurnEvent(id, flight, airport, type, state, LocalDateTime.parse(dateTime));
    }
}
