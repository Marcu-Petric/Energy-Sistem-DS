package com.example.authorization_service.exception;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class UserAlreadyExistsException extends RuntimeException {
    public UserAlreadyExistsException(@NotNull(message = "id must not be null") String username) {
        super("Username '" + username + "' already exists.");
    }
}
