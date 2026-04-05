package com.library.exception;

public class BookNotAvailableException extends RuntimeException {

    public BookNotAvailableException(Long bookId) {
        super("Book with id " + bookId + " is not available for borrowing");
    }

    public BookNotAvailableException(Long bookId, String detail) {
        super("Book with id " + bookId + " is not available: " + detail);
    }
}
