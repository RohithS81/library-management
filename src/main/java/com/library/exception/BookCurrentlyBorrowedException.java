package com.library.exception;

public class BookCurrentlyBorrowedException extends RuntimeException {

    public BookCurrentlyBorrowedException(Long bookId) {
        super("Book with id " + bookId + " cannot be deleted because it is currently borrowed");
    }
}
