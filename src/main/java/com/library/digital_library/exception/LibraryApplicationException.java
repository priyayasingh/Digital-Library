package com.library.digital_library.exception;

public abstract class LibraryApplicationException extends Exception {

    protected LibraryApplicationException(String message) {
        super(message);
    }

    protected LibraryApplicationException(String message, Throwable cause) {
        super(message, cause);
    }
}
