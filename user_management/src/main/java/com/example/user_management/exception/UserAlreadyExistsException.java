package com.example.user_management.exception;

public class UserAlreadyExistsException extends RuntimeException {
    public UserAlreadyExistsException(String username) {
        super("Username '" + username + "' already exists.");
    }
}
