package com.example.authorization_service.model.dtos;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserNameUpdateDTO {
    @NotBlank(message = "Username must not be blank")
    private String username;

    private String name;
}

