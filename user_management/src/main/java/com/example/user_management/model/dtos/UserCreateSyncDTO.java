package com.example.user_management.model.dtos;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for sending user creation to monitoring service
 * Only contains username since UUID is auto-generated
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserCreateSyncDTO {
    @NotBlank(message = "Username must not be blank")
    private String username;
}

