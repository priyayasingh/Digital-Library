package com.library.digital_library.exception;

public class NoAvailableCopiesException extends LibraryApplicationException {

    public NoAvailableCopiesException(String bookTitle) {
        super("No available copies remain for book '" + bookTitle + "'.");
    }
}
