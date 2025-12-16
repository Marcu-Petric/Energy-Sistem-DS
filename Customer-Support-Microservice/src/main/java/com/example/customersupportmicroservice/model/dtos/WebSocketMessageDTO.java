package com.example.customersupportmicroservice.model.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for WebSocket messages between frontend and backend
 * 
 * BEST PRACTICE: Use a consistent message format for all WebSocket communication
 * This makes it easy to identify message types and handle them appropriately
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WebSocketMessageDTO {
    
    /**
     * Message type: "SUPPORT_MESSAGE", "NOTIFICATION", "PING", "PONG", etc.
     * BEST PRACTICE: Use enums or constants for message types to avoid typos
     */
    private String type;
    
    /**
     * Message content (varies by type)
     * For SUPPORT_MESSAGE: contains the user's question
     * For NOTIFICATION: contains notification data
     */
    private String content;
    
    /**
     * Username of the sender
     */
    private String username;
    
    /**
     * Role of the sender (USER or ADMIN)
     */
    private String role;
    
    /**
     * Optional: timestamp
     */
    private Long timestamp;
    
    /**
     * Optional: additional data as JSON string
     */
    private String data;
}

