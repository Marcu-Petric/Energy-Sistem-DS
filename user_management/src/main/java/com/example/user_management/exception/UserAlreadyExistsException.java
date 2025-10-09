package com.example.user_management.exception;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class UserAlreadyExistsException extends RuntimeException {
    public UserAlreadyExistsException(@NotNull(message = "id must not be null") UUID id) {
        super("Username '" + id + "' already exists.");
    }
}
