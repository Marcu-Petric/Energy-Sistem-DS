package com.example.customersupportmicroservice.config;

import com.example.customersupportmicroservice.model.dtos.WebSocketMessageDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

import java.security.Principal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket Session Interceptor
 * 
 * BEST PRACTICE: Track user sessions to enable user-specific messaging
 * 
 * This interceptor:
 * 1. Tracks username per WebSocket session
 * 2. Allows us to send messages to specific users
 * 3. Stores session-to-username mapping
 */
@Component
@Slf4j
public class WebSocketSessionInterceptor implements ChannelInterceptor {

    // Store session ID to username mapping
    // BEST PRACTICE: Use ConcurrentHashMap for thread-safe access
    private final Map<String, String> sessionToUsername = new ConcurrentHashMap<>();
    
    // Store session ID to role mapping
    private final Map<String, String> sessionToRole = new ConcurrentHashMap<>();

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        
        if (accessor != null) {
            StompCommand command = accessor.getCommand();
            String sessionId = accessor.getSessionId();

            if (command == StompCommand.CONNECT) {
                // On connect, we could extract username from headers if needed
                // For now, we'll extract it from the first message
                log.debug("WebSocket session connected: {}", sessionId);
            } else if (command == StompCommand.DISCONNECT) {
                // Clean up on disconnect
                String username = sessionToUsername.remove(sessionId);
                String role = sessionToRole.remove(sessionId);
                log.debug("WebSocket session disconnected: {} (username: {}, role: {})", sessionId, username, role);
            } else if (command == StompCommand.SEND && sessionId != null) {
                // Extract username and role from message payload and store it
                Object payload = message.getPayload();
                if (payload instanceof WebSocketMessageDTO) {
                    WebSocketMessageDTO wsMessage = (WebSocketMessageDTO) payload;
                    if (wsMessage.getUsername() != null) {
                        sessionToUsername.put(sessionId, wsMessage.getUsername());
                        
                        // Store role if provided
                        if (wsMessage.getRole() != null) {
                            sessionToRole.put(sessionId, wsMessage.getRole());
                        }
                        
                        // Set Principal for @SendToUser to work
                        // BEST PRACTICE: Create a simple Principal from username
                        Principal principal = () -> wsMessage.getUsername();
                        accessor.setUser(principal);
                        
                        log.debug("Mapped session {} to username {} with role {}", 
                                sessionId, wsMessage.getUsername(), wsMessage.getRole());
                    }
                }
            }
        }

        return message;
    }

    public String getUsernameForSession(String sessionId) {
        return sessionToUsername.get(sessionId);
    }
    
    public String getRoleForSession(String sessionId) {
        return sessionToRole.get(sessionId);
    }
}

