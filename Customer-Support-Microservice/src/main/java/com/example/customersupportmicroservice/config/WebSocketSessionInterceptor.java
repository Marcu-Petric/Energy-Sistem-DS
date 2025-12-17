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

@Component
@Slf4j
public class WebSocketSessionInterceptor implements ChannelInterceptor {

    private final Map<String, String> sessionToUsername = new ConcurrentHashMap<>();
    private final Map<String, String> sessionToRole = new ConcurrentHashMap<>();

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        
        if (accessor != null) {
            StompCommand command = accessor.getCommand();
            String sessionId = accessor.getSessionId();

            if (command == StompCommand.CONNECT) {
                String username = accessor.getFirstNativeHeader("username");
                log.info(" WebSocket CONNECT - sessionId: {}, username header: {}", sessionId, username);
                if (username != null && !username.isEmpty()) {
                    sessionToUsername.put(sessionId, username);
                    Principal principal = () -> username;
                    accessor.setUser(principal);
                    log.info("WebSocket session connected: {} with username: {} (Principal set)", sessionId, username);
                } else {
                    log.warn("WebSocket session connected: {} (no username in headers)", sessionId);
                }
            } else if (command == StompCommand.SUBSCRIBE) {
                String username = sessionToUsername.get(sessionId);
                String destination = accessor.getDestination();
                log.info(" SUBSCRIBE - session: {}, username: {}, destination: {}", sessionId, username, destination);
                
                if (username != null && !username.isEmpty()) {
                    Principal principal = () -> username;
                    accessor.setUser(principal);
                    log.info(" Set Principal for SUBSCRIBE - session: {}, username: {}, destination: {}", 
                            sessionId, username, destination);
                } else {
                    log.warn(" SUBSCRIBE without username - session: {}, destination: {}", sessionId, destination);
                }
            } else if (command == StompCommand.DISCONNECT) {
                String username = sessionToUsername.remove(sessionId);
                String role = sessionToRole.remove(sessionId);
                log.debug("WebSocket session disconnected: {} (username: {}, role: {})", sessionId, username, role);
            } else if (command == StompCommand.SEND && sessionId != null) {
                Object payload = message.getPayload();
                String destination = accessor.getDestination();
                if (payload instanceof String && destination != null && destination.contains("register-notifications")) {
                    try {
                        String payloadStr = (String) payload;
                        if (payloadStr.contains("\"username\"")) {
                            int usernameIndex = payloadStr.indexOf("\"username\"");
                            if (usernameIndex >= 0) {
                                int startIndex = payloadStr.indexOf("\"", usernameIndex + 11) + 1;
                                int endIndex = payloadStr.indexOf("\"", startIndex);
                                if (startIndex > 0 && endIndex > startIndex) {
                                    String username = payloadStr.substring(startIndex, endIndex);
                                    sessionToUsername.put(sessionId, username);
                                    Principal principal = () -> username;
                                    accessor.setUser(principal);
                                    log.info(" Registered notifications for session {} with username {} (Principal set)", sessionId, username);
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
                        
                        if (wsMessage.getRole() != null) {
                            sessionToRole.put(sessionId, wsMessage.getRole());
                        }
                        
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
    
    public java.util.Set<String> getSessionIdsForUsername(String username) {
        return sessionToUsername.entrySet().stream()
                .filter(entry -> username.equals(entry.getValue()))
                .map(Map.Entry::getKey)
                .collect(java.util.stream.Collectors.toSet());
    }
    
    public boolean hasActiveSession(String username) {
        return sessionToUsername.containsValue(username);
    }
}

