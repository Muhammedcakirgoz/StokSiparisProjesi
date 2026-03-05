package com.example.inventoryapi.exception;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String productName, int available, int requested) {
        super(String.format("Yetersiz stok: '%s' için mevcut: %d, istenen: %d", productName, available, requested));
    }
}
