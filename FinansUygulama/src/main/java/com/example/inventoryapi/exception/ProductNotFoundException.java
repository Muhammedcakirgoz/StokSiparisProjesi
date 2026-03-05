package com.example.inventoryapi.exception;

public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(Long id) {
        super("Ürün bulunamadı: ID = " + id);
    }
}
