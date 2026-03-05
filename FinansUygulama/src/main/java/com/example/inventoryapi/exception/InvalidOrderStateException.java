package com.example.inventoryapi.exception;

import com.example.inventoryapi.entity.OrderStatus;

public class InvalidOrderStateException extends RuntimeException {
    public InvalidOrderStateException(OrderStatus from, OrderStatus to) {
        super(String.format("Geçersiz sipariş durumu geçişi: %s → %s", from, to));
    }
}
