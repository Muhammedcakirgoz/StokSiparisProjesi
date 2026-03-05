package com.example.inventoryapi.exception;

public class UserAlreadyExistsException extends RuntimeException {
    public UserAlreadyExistsException(String username) {
        super("Bu kullanıcı adı zaten mevcut: " + username);
    }
}
