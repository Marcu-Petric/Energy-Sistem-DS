package com.example.authorization_service.model.dtos;

import com.example.authorization_service.model.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegisterRequest(
        @NotBlank(message = "Username must not be blank")
        String username,

        @NotBlank(message = "Password must not be blank")
        String password,

        @NotNull(message = "Role must not be null")
        Role role
) {
}
