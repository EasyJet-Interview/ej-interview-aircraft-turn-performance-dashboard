package com.easyjet.turnperformance.parser;

import com.easyjet.turnperformance.domain.AirportSla;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses airport SLA rows from the supplied markdown table format.
 */
public class SlaMarkdownParser {

    private static final Pattern SLA_ROW = Pattern.compile(
            "\\|[^|]+\\|\\s*`([A-Z]{3})`\\s*\\|\\s*(\\d+)\\s+minutes\\s*\\|",
            Pattern.CASE_INSENSITIVE);

    public List<AirportSla> parse(String markdown) {
        List<AirportSla> slas = new ArrayList<>();
        Matcher matcher = SLA_ROW.matcher(markdown);
        while (matcher.find()) {
            String airportCode = matcher.group(1).toUpperCase();
            int targetTurnMinutes = Integer.parseInt(matcher.group(2));
            slas.add(new AirportSla(airportCode, targetTurnMinutes));
        }
        if (slas.isEmpty()) {
            throw new IllegalStateException("No airport SLA rows found in markdown");
        }
        return List.copyOf(slas);
    }
}
