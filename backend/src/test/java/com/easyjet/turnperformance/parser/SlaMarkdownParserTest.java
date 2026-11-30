package com.easyjet.turnperformance.parser;

import com.easyjet.turnperformance.domain.AirportSla;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SlaMarkdownParserTest {

    private final SlaMarkdownParser parser = new SlaMarkdownParser();

    @Test
    void parseExtractsAllFiveAirportsInOrder() {
        String markdown = """
                # Airport turn SLAs

                | Airport | Airport code | Target turn time |
                |---|---|---:|
                | London Gatwick | `LGW` | 40 minutes |
                | London Luton | `LTN` | 35 minutes |
                | Manchester | `MAN` | 42 minutes |
                | Bristol | `BRS` | 38 minutes |
                | Amsterdam Schiphol | `AMS` | 45 minutes |
                """;

        List<AirportSla> slas = parser.parse(markdown);

        assertEquals(5, slas.size());
        assertEquals(new AirportSla("LGW", 40), slas.get(0));
        assertEquals(new AirportSla("LTN", 35), slas.get(1));
        assertEquals(new AirportSla("MAN", 42), slas.get(2));
        assertEquals(new AirportSla("BRS", 38), slas.get(3));
        assertEquals(new AirportSla("AMS", 45), slas.get(4));
    }

    @Test
    void parseNormalizesAirportCodeToUpperCase() {
        String markdown = """
                | Airport | Airport code | Target turn time |
                |---|---|---:|
                | London Gatwick | `lgw` | 40 minutes |
                """;

        List<AirportSla> slas = parser.parse(markdown);

        assertEquals(1, slas.size());
        assertEquals("LGW", slas.get(0).airportCode());
        assertEquals(40, slas.get(0).targetTurnMinutes());
    }

    @Test
    void parseFailsWhenNoSlaRowsPresent() {
        assertThrows(IllegalStateException.class, () -> parser.parse("# empty document"));
    }
}
