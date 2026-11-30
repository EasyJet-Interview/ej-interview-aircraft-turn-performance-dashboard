package com.easyjet.turnperformance.validation;

import com.easyjet.turnperformance.api.exception.InvalidDateRangeException;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Validates inclusive from/to dates for performance endpoints.
 */
@Component
public class DateRangeValidator {

    /**
     * Ensures {@code from} is on or before {@code to}.
     *
     * @throws InvalidDateRangeException if {@code from} is after {@code to}
     */
    public void validateInclusiveRange(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new InvalidDateRangeException("'from' must be on or before 'to'");
        }
    }
}
