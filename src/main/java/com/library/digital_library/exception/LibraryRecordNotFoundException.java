package com.library.digital_library.exception;

public class LibraryRecordNotFoundException extends LibraryApplicationException {

    public LibraryRecordNotFoundException(Long id) {
        super("Library record with ID " + id + " was not found.");
    }
}
