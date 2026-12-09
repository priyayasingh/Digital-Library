package com.library.digital_library.service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.TimeZone;

import com.library.digital_library.exception.InvalidDateException;

public final class CalendarDateParser {

    private CalendarDateParser() {
    }

    public static Calendar parse(String value, String fieldName) throws InvalidDateException {
        if (value == null || value.isBlank()) {
            throw new InvalidDateException(fieldName + " is required.");
        }
        if (!value.matches("[0-9]{2}-[0-9]{2}-[0-9]{4}")) {
            throw new InvalidDateException(
                    "Invalid Date Format! Please enter the date in DD-MM-YYYY format.");
        }

        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        formatter.setLenient(false);
        formatter.setTimeZone(TimeZone.getTimeZone("UTC"));
        try {
            Date parsedDate = formatter.parse(value);
            Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
            calendar.setTime(parsedDate);
            return calendar;
        } catch (ParseException ex) {
            throw new InvalidDateException("Invalid Date! The entered calendar date does not exist.", ex);
        }
    }
}
