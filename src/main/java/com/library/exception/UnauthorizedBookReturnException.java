package com.library.exception;

public class UnauthorizedBookReturnException extends RuntimeException {

    public UnauthorizedBookReturnException(Long bookId, Long clientId) {
        super("Client with id " + clientId + " is not authorized to return book with id " + bookId + ". Only the original borrower can return this book.");
    }
}
