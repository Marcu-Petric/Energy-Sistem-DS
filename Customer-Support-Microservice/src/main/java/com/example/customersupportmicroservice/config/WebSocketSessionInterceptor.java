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
                // Extract username from CONNECT headers if provided
                String username = accessor.getFirstNativeHeader("username");
                log.info("🔌 WebSocket CONNECT - sessionId: {}, username header: {}", sessionId, username);
                if (username != null && !username.isEmpty()) {
                    sessionToUsername.put(sessionId, username);
                    Principal principal = () -> username;
                    accessor.setUser(principal);
                    log.info("✅ WebSocket session connected: {} with username: {} (Principal set)", sessionId, username);
                } else {
                    log.warn("⚠️ WebSocket session connected: {} (no username in headers)", sessionId);
                }
            } else if (command == StompCommand.SUBSCRIBE) {
                // When user subscribes, ensure Principal is set if we have username
                // This is CRITICAL for convertAndSendToUser to work
                String username = sessionToUsername.get(sessionId);
                String destination = accessor.getDestination();
                log.info("🔔 SUBSCRIBE - session: {}, username: {}, destination: {}", sessionId, username, destination);
                
                if (username != null && !username.isEmpty()) {
                    Principal principal = () -> username;
                    accessor.setUser(principal);
                    log.info("✅ Set Principal for SUBSCRIBE - session: {}, username: {}, destination: {}", 
                            sessionId, username, destination);
                } else {
                    log.warn("⚠️ SUBSCRIBE without username - session: {}, destination: {}", sessionId, destination);
                }
            } else if (command == StompCommand.DISCONNECT) {
                // Clean up on disconnect
                String username = sessionToUsername.remove(sessionId);
                String role = sessionToRole.remove(sessionId);
                log.debug("WebSocket session disconnected: {} (username: {}, role: {})", sessionId, username, role);
            } else if (command == StompCommand.SEND && sessionId != null) {
                // Extract username and role from message payload and store it
                Object payload = message.getPayload();
                
                // Handle registration message for notifications
                // Check if this is a registration message by destination
                String destination = accessor.getDestination();
                if (payload instanceof String && destination != null && destination.contains("register-notifications")) {
                    try {
                        // Try to parse as JSON to extract username
                        String payloadStr = (String) payload;
                        if (payloadStr.contains("\"username\"")) {
                            // Extract username from JSON string
                            // Simple extraction: look for "username":"value"
                            int usernameIndex = payloadStr.indexOf("\"username\"");
                            if (usernameIndex >= 0) {
                                int startIndex = payloadStr.indexOf("\"", usernameIndex + 11) + 1;
                                int endIndex = payloadStr.indexOf("\"", startIndex);
                                if (startIndex > 0 && endIndex > startIndex) {
                                    String username = payloadStr.substring(startIndex, endIndex);
                                    sessionToUsername.put(sessionId, username);
                                    Principal principal = () -> username;
                                    accessor.setUser(principal);
                                    log.info("✅ Registered notifications for session {} with username {} (Principal set)", sessionId, username);
                                }
                            }
                        }
                    } catch (Exception e) {
                        log.debug("Could not parse registration message: {}", e.getMessage());
                    }
                }
                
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
    
    /**
     * Get all session IDs for a given username
     * Useful for debugging and direct session messaging
     */
    public java.util.Set<String> getSessionIdsForUsername(String username) {
        return sessionToUsername.entrySet().stream()
                .filter(entry -> username.equals(entry.getValue()))
                .map(Map.Entry::getKey)
                .collect(java.util.stream.Collectors.toSet());
    }
    
    /**
     * Check if a username has any active sessions
     */
    public boolean hasActiveSession(String username) {
        return sessionToUsername.containsValue(username);
    }
}

