package com.library.digital_library.exception;

public class InvalidBookCopiesException extends LibraryApplicationException {

    public InvalidBookCopiesException(int copies) {
        super("Book copies must be greater than zero; received " + copies + ".");
    }
}
