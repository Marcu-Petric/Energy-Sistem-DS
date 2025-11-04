package com.example.authorization_service.model.dtos;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RollbackRequest {

    @NotBlank(message = "Token must not be blank")
    private String token;
}

