package com.library.digital_library.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

import org.junit.jupiter.api.Test;

import com.library.digital_library.exception.InvalidDateException;

class FineCalculatorTest {

    private final FineCalculator fineCalculator = new FineCalculator();

    @Test
    void returnOnDueDateHasNoLateDaysOrFine() throws InvalidDateException {
        Calendar dueDate = date(2026, Calendar.MARCH, 10);

        assertEquals(0, fineCalculator.calculateLateDays(dueDate, date(2026, Calendar.MARCH, 10)));
        assertEquals(0, fineCalculator.calculateFine(dueDate, date(2026, Calendar.MARCH, 10)));
    }

    @Test
    void returnBeforeDueDateIsInvalid() {
        assertThrows(InvalidDateException.class, () -> fineCalculator.calculateLateDays(
                date(2026, Calendar.MARCH, 10), date(2026, Calendar.MARCH, 8)));
    }

    @Test
    void countsLateDaysAcrossMonthAndYearBoundaries() throws InvalidDateException {
        Calendar dueDate = date(2025, Calendar.DECEMBER, 30);
        Calendar returnDate = date(2026, Calendar.JANUARY, 2);

        assertEquals(3, fineCalculator.calculateLateDays(dueDate, returnDate));
        assertEquals(15, fineCalculator.calculateFine(dueDate, returnDate));
    }

    @Test
    void countsLeapDayCorrectly() throws InvalidDateException {
        assertEquals(2, fineCalculator.calculateLateDays(
                date(2024, Calendar.FEBRUARY, 28), date(2024, Calendar.MARCH, 1)));
    }

    private Calendar date(int year, int month, int day) {
        Calendar date = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        date.clear();
        date.set(year, month, day, 0, 0, 0);
        return date;
    }
}
