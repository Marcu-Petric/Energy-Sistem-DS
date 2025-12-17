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

@Controller
@RequiredArgsConstructor
@Slf4j
public class WebSocketController {

    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/admin-chat")
    public void handleAdminChatMessage(@Payload WebSocketMessageDTO message, Principal principal) {
        String username = principal != null ? principal.getName() : message.getUsername();
        String role = message.getRole();
        
        log.info("Received admin-chat message from user '{}' (role: {}): {}", username, role, message.getContent());

        if (!"USER_MESSAGE".equals(message.getType()) && !"ADMIN_MESSAGE".equals(message.getType())) {
            log.warn("Invalid message type: {}. Expected USER_MESSAGE or ADMIN_MESSAGE", message.getType());
            messagingTemplate.convertAndSend("/topic/admin-chat", 
                    createErrorResponse(username, role, "Invalid message type"));
            return;
        }

        WebSocketMessageDTO response = new WebSocketMessageDTO();
        response.setType(message.getType());
        response.setContent(message.getContent());
        response.setUsername(username);
        response.setRole(role != null ? role : "USER");
        response.setTimestamp(Instant.now().toEpochMilli());

        log.debug("Broadcasting admin-chat message from '{}' (role: {}) to all connected clients", 
                username, role);

        messagingTemplate.convertAndSend("/topic/admin-chat", response);
    }

    @MessageMapping("/ping")
    public void handlePing(@Payload WebSocketMessageDTO message, Principal principal) {
        String username = principal != null ? principal.getName() : message.getUsername();
        log.debug("Received ping from user '{}'", username);
        
        WebSocketMessageDTO pong = new WebSocketMessageDTO();
        pong.setType("PONG");
        pong.setContent("pong");
        pong.setUsername("System");
        pong.setTimestamp(Instant.now().toEpochMilli());
        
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

