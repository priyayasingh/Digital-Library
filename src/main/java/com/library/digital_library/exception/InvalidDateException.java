package com.library.digital_library.exception;

public class InvalidDateException extends LibraryApplicationException {

    public InvalidDateException(String message) {
        super(message);
    }

    public InvalidDateException(String message, Throwable cause) {
        super(message, cause);
    }
}
