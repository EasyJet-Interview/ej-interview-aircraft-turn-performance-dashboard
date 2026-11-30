package com.easyjet.turnperformance.service;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TurnCalculatorTest {

    private final TurnCalculator calculator = new TurnCalculator();

    @Test
    void minutesBetweenReturnsElapsedMinutes() {
        LocalDateTime start = LocalDateTime.parse("2026-08-03T06:02:00");
        LocalDateTime end = LocalDateTime.parse("2026-08-03T06:36:00");

        assertEquals(34, calculator.minutesBetween(start, end));
    }

    @Test
    void metSlaIsTrueWhenTotalIsWithinTarget() {
        assertTrue(calculator.metSla(34, 40));
        assertTrue(calculator.metSla(40, 40));
    }

    @Test
    void metSlaIsFalseWhenTotalExceedsTarget() {
        assertFalse(calculator.metSla(41, 40));
    }
}
