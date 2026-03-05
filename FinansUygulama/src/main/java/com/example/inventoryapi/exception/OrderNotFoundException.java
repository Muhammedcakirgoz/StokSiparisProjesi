package com.example.inventoryapi.exception;

public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(Long id) {
        super("Sipariş bulunamadı: ID = " + id);
    }
}
