package com.bookstore.exception;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(String bookTitle, int requested, int available) {
        super(String.format(
                "Insufficient stock for '%s': requested %d, available %d",
                bookTitle, requested, available));
    }
}
