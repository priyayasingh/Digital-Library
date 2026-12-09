package com.library.digital_library.exception;

public class InvalidInputException extends LibraryApplicationException {

    public InvalidInputException(String message) {
        super(message);
    }

    public InvalidInputException(String message, Throwable cause) {
        super(message, cause);
    }
}
