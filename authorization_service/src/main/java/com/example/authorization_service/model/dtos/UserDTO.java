package com.example.authorization_service.model.dtos;

import java.util.UUID;

public record UserDTO(
        UUID id,
        String username,
        String role,
        String name
) {
}
