package com.library.digital_library.exception;

public class BookAlreadyReturnedException extends LibraryApplicationException {

    public BookAlreadyReturnedException(Long id) {
        super("Issue record with ID " + id + " has already been returned.");
    }
}
