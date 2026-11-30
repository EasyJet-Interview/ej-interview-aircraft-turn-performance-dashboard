package com.easyjet.turnperformance.validation;

import com.easyjet.turnperformance.api.exception.InvalidDateRangeException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DateRangeValidatorTest {

    private final DateRangeValidator validator = new DateRangeValidator();

    @Test
    void validateInclusiveRangeAcceptsValidRange() {
        assertDoesNotThrow(() -> validator.validateInclusiveRange(
                LocalDate.parse("2026-08-03"),
                LocalDate.parse("2026-08-09")));
    }

    @Test
    void validateInclusiveRangeAllowsSameFromAndTo() {
        LocalDate day = LocalDate.parse("2026-08-03");
        assertDoesNotThrow(() -> validator.validateInclusiveRange(day, day));
    }

    @Test
    void validateInclusiveRangeRejectsFromAfterTo() {
        assertThrows(InvalidDateRangeException.class,
                () -> validator.validateInclusiveRange(
                        LocalDate.parse("2026-08-09"),
                        LocalDate.parse("2026-08-03")));
    }
}
