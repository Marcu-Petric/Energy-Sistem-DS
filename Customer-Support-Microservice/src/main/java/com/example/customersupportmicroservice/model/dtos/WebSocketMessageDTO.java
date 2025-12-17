package com.example.customersupportmicroservice.model.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WebSocketMessageDTO {
    
    private String type;
    private String content;
    private String username;
    private String role;
    private Long timestamp;
    private String data;
}

