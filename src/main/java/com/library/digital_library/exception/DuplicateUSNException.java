package com.library.digital_library.exception;

public class DuplicateUSNException extends LibraryApplicationException {

    public DuplicateUSNException(String usn) {
        super("A student with USN " + usn + " is already registered.");
    }

    public DuplicateUSNException(String usn, Throwable cause) {
        super("A student with USN " + usn + " is already registered.", cause);
    }
}
