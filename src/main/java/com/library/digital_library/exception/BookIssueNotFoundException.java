package com.library.digital_library.exception;

public class BookIssueNotFoundException extends LibraryApplicationException {

    public BookIssueNotFoundException(Long id) {
        super("Issue record with ID " + id + " was not found.");
    }
}
