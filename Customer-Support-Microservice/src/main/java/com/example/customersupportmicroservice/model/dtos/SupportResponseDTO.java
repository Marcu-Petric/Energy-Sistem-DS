package com.example.customersupportmicroservice.model.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SupportResponseDTO {
    
    private String response;
    private String responseType; // "RULE_BASED", "AI" (for future use)
}

