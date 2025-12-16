package com.example.websocketmicroservice.controller;

import com.example.websocketmicroservice.model.dto.WebSocketMessageDTO;
import com.example.websocketmicroservice.service.CustomerSupportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

import java.security.Principal;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * WebSocket Controller for handling real-time messages
 * 
 * BEST PRACTICES EXPLAINED:
 * 
 * 1. @MessageMapping: Maps incoming WebSocket messages to handler methods
 *    - Client sends to "/app/support" -> this method handles it
 *    - The "/app" prefix is configured in WebSocketConfig
 * 
 * 2. @SendTo: Broadcasts message to all subscribers of the destination
 *    - "/topic/support" means all clients subscribed to this topic receive the message
 *    - Use for public chat or broadcasts
 * 
 * 3. @SendToUser: Sends message only to the specific user who sent the request
 *    - "/user/queue/support" means only that user receives the response
 *    - Use for private responses (like customer support)
 * 
 * 4. SimpMessagingTemplate: For more control over message sending
 *    - Can send to specific users, topics, or sessions
 *    - Useful for targeted notifications
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class WebSocketController {

    private final CustomerSupportService customerSupportService;
    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Handle customer support messages
     * 
     * BEST PRACTICE: Use @SendToUser for private responses
     * Spring automatically routes to the correct user based on Principal
     * 
     * Flow:
     * 1. Client sends message to "/app/support" with type="SUPPORT_MESSAGE"
     * 2. WebSocketSessionInterceptor extracts username and sets Principal
     * 3. This method processes it
     * 4. Calls Customer Support service
     * 5. @SendToUser sends response back to "/user/queue/support" (only that user receives it)
     */
    @MessageMapping("/support")
    @SendToUser("/queue/support")
    public WebSocketMessageDTO handleSupportMessage(@Payload WebSocketMessageDTO message, Principal principal) {
        // Get username from Principal (set by interceptor) or fallback to message
        String username = principal != null ? principal.getName() : message.getUsername();
        
        log.info("Received support message from user '{}': {}", username, message.getContent());

        // Validate message type
        if (!"SUPPORT_MESSAGE".equals(message.getType())) {
            log.warn("Invalid message type: {}", message.getType());
            return createErrorResponse(username, "Invalid message type");
        }

        // Get response from Customer Support service
        Map<String, String> supportResponse = customerSupportService.getSupportResponse(
                message.getContent(), 
                username
        );

        // Create response message
        WebSocketMessageDTO response = new WebSocketMessageDTO();
        response.setType("SUPPORT_RESPONSE");
        response.setContent(supportResponse.get("response"));
        response.setUsername("Support Bot");
        response.setTimestamp(Instant.now().toEpochMilli());
        response.setData(supportResponse.get("responseType"));

        log.debug("Sending support response to user '{}': type={}", 
                username, supportResponse.get("responseType"));

        return response;
    }

    /**
     * Handle ping messages (for connection health checks)
     * 
     * BEST PRACTICE: Implement ping/pong for connection health monitoring
     * Clients can send periodic pings to check if connection is alive
     */
    @MessageMapping("/ping")
    @SendToUser("/queue/pong")
    public WebSocketMessageDTO handlePing(@Payload WebSocketMessageDTO message, Principal principal) {
        String username = principal != null ? principal.getName() : message.getUsername();
        log.debug("Received ping from user '{}'", username);
        
        WebSocketMessageDTO pong = new WebSocketMessageDTO();
        pong.setType("PONG");
        pong.setContent("pong");
        pong.setTimestamp(Instant.now().toEpochMilli());
        
        return pong;
    }

    private WebSocketMessageDTO createErrorResponse(String username, String errorMessage) {
        WebSocketMessageDTO error = new WebSocketMessageDTO();
        error.setType("ERROR");
        error.setContent(errorMessage);
        error.setUsername("System");
        error.setTimestamp(Instant.now().toEpochMilli());
        return error;
    }
}

