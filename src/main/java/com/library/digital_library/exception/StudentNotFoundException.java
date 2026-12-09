package com.library.digital_library.exception;

public class StudentNotFoundException extends LibraryApplicationException {

    public StudentNotFoundException(Long id) {
        super("Student with ID " + id + " was not found.");
    }
}
