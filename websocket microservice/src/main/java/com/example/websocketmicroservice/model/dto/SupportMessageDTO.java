package com.example.websocketmicroservice.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for customer support chat messages
 * This is sent to the Customer Support microservice
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SupportMessageDTO {
    
    private String message;
    private String username;
}

