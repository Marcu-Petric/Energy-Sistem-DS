package com.example.customersupportmicroservice.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * WebSocket Configuration
 * 
 * BEST PRACTICES EXPLAINED:
 * 
 * 1. STOMP Protocol: We use STOMP (Simple Text Oriented Messaging Protocol) over WebSocket
 *    - STOMP provides a frame-based protocol for messaging
 *    - Makes it easier to handle different message types
 *    - Better than raw WebSocket for complex applications
 * 
 * 2. Message Broker: 
 *    - "/topic" prefix: For broadcasting to multiple clients (one-to-many)
 *    - "/queue" prefix: For point-to-point messaging (one-to-one)
 *    - "/user" prefix: For user-specific destinations
 * 
 * 3. Client Destination Prefix "/app":
 *    - Messages sent from client with "/app" prefix go to @MessageMapping handlers
 *    - Example: Client sends to "/app/support" -> handled by @MessageMapping("/support")
 * 
 * 4. CORS Configuration:
 *    - setAllowedOrigins: Controls which domains can connect
 *    - Important for security - only allow your frontend domain
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Value("${websocket.allowed.origins:http://localhost}")
    private String allowedOrigins;

    @Autowired
    private WebSocketSessionInterceptor sessionInterceptor;

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // Enable a simple in-memory message broker to carry messages back to clients
        // Messages prefixed with "/topic" will be routed to message broker
        config.enableSimpleBroker("/topic", "/queue", "/user");
        
        // Messages from clients should be prefixed with "/app"
        // This helps distinguish between messages that go to message broker vs message handlers
        config.setApplicationDestinationPrefixes("/app");
        
        // BEST PRACTICE: Use "/user" prefix for user-specific messages
        // This allows sending messages to specific users by username
        config.setUserDestinationPrefix("/user");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Register the WebSocket endpoint
        // Clients will connect to: ws://localhost:8085/ws
        registry.addEndpoint("/ws")
                .setAllowedOrigins(allowedOrigins.split(","))
                .withSockJS(); // Enable SockJS fallback options
        
        // BEST PRACTICE: SockJS provides fallback options for browsers that don't support WebSocket
        // It automatically falls back to HTTP polling if WebSocket is not available
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        // BEST PRACTICE: Add interceptor to track user sessions
        // This allows us to identify which user is in which session
        registration.interceptors(sessionInterceptor);
    }
}

