package com.example.customersupportmicroservice.controller;

import com.example.customersupportmicroservice.model.dtos.WebSocketMessageDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.time.Instant;

/**
 * WebSocket Controller for handling admin-user messaging
 * 
 * ADMIN-USER GROUP CHAT:
 * - Simple group chat model: all messages broadcast to all connected clients
 * - Users can send messages to admins
 * - Admins can respond to users
 * - Both users and admins see all messages in real-time
 * 
 * BEST PRACTICES EXPLAINED:
 * 
 * 1. @MessageMapping: Maps incoming WebSocket messages to handler methods
 *    - Client sends to "/app/admin-chat" -> this method handles it
 *    - The "/app" prefix is configured in WebSocketConfig
 * 
 * 2. SimpMessagingTemplate: Broadcasts message to all subscribers of the topic
 *    - "/topic/admin-chat" means all connected clients receive the message
 *    - Use for group chat / broadcasting
 * 
 * Flow:
 * 1. User/Admin connects via WebSocket through Traefik (ws://localhost/ws)
 * 2. Client subscribes to "/topic/admin-chat" to receive messages
 * 3. Client sends message to "/app/admin-chat" with type="USER_MESSAGE" or "ADMIN_MESSAGE"
 * 4. WebSocketSessionInterceptor extracts username and role, sets Principal
 * 5. This method broadcasts the message to all connected clients via SimpMessagingTemplate
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class WebSocketController {

    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Handle admin-user chat messages via WebSocket (Group Chat)
     * 
     * BEST PRACTICE: Use SimpMessagingTemplate for broadcasting to all clients
     * All users and admins subscribed to /topic/admin-chat will receive the message
     */
    @MessageMapping("/admin-chat")
    public void handleAdminChatMessage(@Payload WebSocketMessageDTO message, Principal principal) {
        // Get username from Principal (set by interceptor) or fallback to message
        String username = principal != null ? principal.getName() : message.getUsername();
        String role = message.getRole(); // Role should be provided in the message payload
        
        log.info("Received admin-chat message from user '{}' (role: {}): {}", username, role, message.getContent());

        // Validate message type
        if (!"USER_MESSAGE".equals(message.getType()) && !"ADMIN_MESSAGE".equals(message.getType())) {
            log.warn("Invalid message type: {}. Expected USER_MESSAGE or ADMIN_MESSAGE", message.getType());
            messagingTemplate.convertAndSend("/topic/admin-chat", 
                    createErrorResponse(username, role, "Invalid message type"));
            return;
        }

        // Create response message with all necessary information
        WebSocketMessageDTO response = new WebSocketMessageDTO();
        response.setType(message.getType()); // Keep the same type (USER_MESSAGE or ADMIN_MESSAGE)
        response.setContent(message.getContent());
        response.setUsername(username);
        response.setRole(role != null ? role : "USER"); // Default to USER if not provided
        response.setTimestamp(Instant.now().toEpochMilli());

        log.debug("Broadcasting admin-chat message from '{}' (role: {}) to all connected clients", 
                username, role);

        // Broadcast to all subscribers of /topic/admin-chat
        messagingTemplate.convertAndSend("/topic/admin-chat", response);
    }

    /**
     * Handle ping messages (for connection health checks)
     * 
     * BEST PRACTICE: Implement ping/pong for connection health monitoring
     * Clients can send periodic pings to check if connection is alive
     */
    @MessageMapping("/ping")
    public void handlePing(@Payload WebSocketMessageDTO message, Principal principal) {
        String username = principal != null ? principal.getName() : message.getUsername();
        log.debug("Received ping from user '{}'", username);
        
        WebSocketMessageDTO pong = new WebSocketMessageDTO();
        pong.setType("PONG");
        pong.setContent("pong");
        pong.setUsername("System");
        pong.setTimestamp(Instant.now().toEpochMilli());
        
        // Broadcast pong to all subscribers
        messagingTemplate.convertAndSend("/topic/pong", pong);
    }

    private WebSocketMessageDTO createErrorResponse(String username, String role, String errorMessage) {
        WebSocketMessageDTO error = new WebSocketMessageDTO();
        error.setType("ERROR");
        error.setContent(errorMessage);
        error.setUsername("System");
        error.setRole("SYSTEM");
        error.setTimestamp(Instant.now().toEpochMilli());
        return error;
    }
}

