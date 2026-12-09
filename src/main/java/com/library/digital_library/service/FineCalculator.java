package com.library.digital_library.service;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

import org.springframework.stereotype.Service;

import com.library.digital_library.exception.InvalidDateException;

@Service
public class FineCalculator {

    private static final int FINE_PER_DAY = 5;

    public long calculateLateDays(Calendar dueDate, Calendar returnDate) throws InvalidDateException {
        if (dueDate == null || returnDate == null) {
            throw new InvalidDateException("Due date and return date are required.");
        }

        long dueDay = utcDay(dueDate);
        long returnDay = utcDay(returnDate);
        if (returnDay < dueDay) {
            throw new InvalidDateException(
                    "Invalid Date! Actual return date cannot be earlier than the due date.");
        }

        return returnDay - dueDay;
    }

    public long calculateLateDaysForBookReturn(Calendar dueDate, Calendar returnDate)
            throws InvalidDateException {
        if (dueDate == null || returnDate == null) {
            throw new InvalidDateException("Due date and return date are required.");
        }
        return Math.max(0, utcDay(returnDate) - utcDay(dueDate));
    }

    public long calculateFine(Calendar dueDate, Calendar returnDate) throws InvalidDateException {
        return calculateLateDays(dueDate, returnDate) * FINE_PER_DAY;
    }

    public long calculateFineForBookReturn(Calendar dueDate, Calendar returnDate)
            throws InvalidDateException {
        return calculateLateDaysForBookReturn(dueDate, returnDate) * FINE_PER_DAY;
    }

    public boolean isBefore(Calendar firstDate, Calendar secondDate) throws InvalidDateException {
        if (firstDate == null || secondDate == null) {
            throw new InvalidDateException("Dates are required.");
        }
        return utcDay(firstDate) < utcDay(secondDate);
    }

    private long utcDay(Calendar date) {
        Calendar normalized = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        normalized.clear();
        normalized.set(date.get(Calendar.YEAR), date.get(Calendar.MONTH), date.get(Calendar.DAY_OF_MONTH));
        return Math.floorDiv(normalized.getTimeInMillis(), 86_400_000L);
    }
}