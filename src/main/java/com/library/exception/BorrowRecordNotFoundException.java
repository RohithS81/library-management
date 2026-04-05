package com.library.exception;

public class BorrowRecordNotFoundException extends RuntimeException {

    public BorrowRecordNotFoundException(Long bookId) {
        super("No active borrow record found for book id: " + bookId + ". The book may not be currently borrowed.");
    }
}
