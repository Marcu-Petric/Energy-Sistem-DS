package com.example.customersupportmicroservice.model.dtos;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SupportRequestDTO {
    
    @NotBlank(message = "Message cannot be blank")
    private String message;
    
    private String username;
}

