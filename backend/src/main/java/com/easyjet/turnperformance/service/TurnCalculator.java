package com.easyjet.turnperformance.service;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Calculates turn durations and whether an SLA target was met.
 */
@Component
public class TurnCalculator {

    /**
     * Returns elapsed minutes between two local date-times.
     *
     * @param start start date-time
     * @param end   end date-time
     * @return minutes between {@code start} and {@code end}
     */
    public long minutesBetween(LocalDateTime start, LocalDateTime end) {
        return ChronoUnit.MINUTES.between(start, end);
    }

    /**
     * Returns whether the turn duration meets the SLA target.
     *
     * @param totalTurnMinutes  actual turn duration in minutes
     * @param slaTargetMinutes  airport SLA target in minutes
     * @return {@code true} when {@code totalTurnMinutes <= slaTargetMinutes}
     */
    public boolean metSla(long totalTurnMinutes, int slaTargetMinutes) {
        return totalTurnMinutes <= slaTargetMinutes;
    }
}
