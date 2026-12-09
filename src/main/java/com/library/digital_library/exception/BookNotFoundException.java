package com.library.digital_library.exception;

public class BookNotFoundException extends LibraryApplicationException {

    public BookNotFoundException(Long id) {
        super("Book with ID " + id + " was not found.");
    }
}
