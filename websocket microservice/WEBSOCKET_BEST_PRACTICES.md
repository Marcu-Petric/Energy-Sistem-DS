# WebSocket Microservice - Best Practices

## Overview
This WebSocket microservice handles real-time customer support chat communication between the frontend and the Customer Support microservice.

## Architecture

### Flow Diagram
```
Frontend (React) 
    ↓ WebSocket (STOMP)
WebSocket Service (Port 8086)
    ↓ HTTP (Internal, API Key Auth)
Customer Support Service (Port 8085)
    ↓ HTTP (External API)
Gemini AI API
```

## Best Practices Implemented

### 1. **STOMP Protocol Over Raw WebSocket**
- **Why**: STOMP provides a frame-based messaging protocol that's easier to work with than raw WebSocket
- **Implementation**: Using Spring's STOMP support with SockJS fallback
- **Benefits**: 
  - Structured message format
  - Built-in message routing
  - Better error handling

### 2. **SockJS Fallback**
- **Why**: Not all browsers support WebSocket, and some networks block WebSocket connections
- **Implementation**: `.withSockJS()` in WebSocketConfig
- **Benefits**: Automatically falls back to HTTP polling if WebSocket is unavailable

### 3. **User-Specific Messaging**
- **Why**: Customer support responses should only go to the requesting user
- **Implementation**: 
  - `WebSocketSessionInterceptor` tracks username per session
  - Sets `Principal` for Spring's user routing
  - Uses `@SendToUser` annotation for targeted messaging
- **Benefits**: Secure, private messaging per user

### 4. **Message Format Standardization**
- **Why**: Consistent message structure makes handling easier
- **Implementation**: `WebSocketMessageDTO` with fields:
  - `type`: Message type (SUPPORT_MESSAGE, SUPPORT_RESPONSE, etc.)
  - `content`: Message content
  - `username`: Sender username
  - `timestamp`: Message timestamp
  - `data`: Additional data (e.g., responseType)
- **Benefits**: Easy to extend and handle different message types

### 5. **Internal Service Security**
- **Why**: Services communicate internally but still need authentication
- **Implementation**: API Key authentication via `X-API-Key` header
- **Configuration**: API key stored in environment variables
- **Benefits**: Simple, effective for internal service-to-service communication

### 6. **Asynchronous HTTP Calls**
- **Why**: WebSocket threads should remain responsive
- **Implementation**: Using Spring WebFlux `WebClient` for async HTTP calls
- **Benefits**: Non-blocking, better performance

### 7. **Error Handling**
- **Why**: External services can fail, need graceful degradation
- **Implementation**: 
  - Try-catch in `CustomerSupportService`
  - Fallback error messages
  - Logging for debugging
- **Benefits**: Service remains available even if Customer Support service is down

### 8. **Connection Health Monitoring**
- **Why**: Detect and handle connection issues
- **Implementation**: Ping/pong mechanism
- **Benefits**: Can detect dead connections and reconnect

### 9. **CORS Configuration**
- **Why**: Security - only allow trusted origins
- **Implementation**: `setAllowedOrigins()` in WebSocketConfig
- **Benefits**: Prevents unauthorized access

### 10. **Message Broker Destinations**
- **Prefixes**:
  - `/topic`: Broadcast messages (one-to-many)
  - `/queue`: Point-to-point messages (one-to-one)
  - `/user`: User-specific messages (automatically routed)
- **Client destinations**: `/app` prefix routes to `@MessageMapping` handlers

## Configuration

### Application Properties
```properties
# Server
server.port=8080  # Inside Docker container

# Customer Support Service
customer.support.url=http://customer-support:8080
customer.support.api.key=YOUR_INTERNAL_API_KEY

# WebSocket
websocket.endpoint=/ws
websocket.allowed.origins=http://localhost,http://localhost:3000
```

### Docker Configuration
- **Host Port**: 8086
- **Container Port**: 8080
- **Network**: `proxy-network` (Docker network)
- **Depends on**: `customer-support` service

## Frontend Integration

### Connection
```javascript
const socket = new SockJS('http://localhost:8086/ws');
const client = new Client({
    webSocketFactory: () => socket,
    // ... configuration
});
```

### Sending Messages
```javascript
client.publish({
    destination: '/app/support',
    body: JSON.stringify({
        type: 'SUPPORT_MESSAGE',
        content: 'Hello',
        username: 'user123',
        timestamp: Date.now()
    })
});
```

### Receiving Messages
```javascript
client.subscribe('/user/queue/support', (message) => {
    const response = JSON.parse(message.body);
    // Handle response
});
```

## Testing

### Manual Testing
1. Start all services: `docker compose up`
2. Open frontend: `http://localhost:3000`
3. Navigate to `/support`
4. Send messages and verify responses

### Postman Testing
- WebSocket connections can be tested using Postman's WebSocket feature
- Connect to: `ws://localhost:8086/ws`
- Send STOMP frames manually

## Security Considerations

### Current Implementation
- API Key authentication for internal services
- CORS restrictions
- User-specific message routing

### Future Enhancements
- JWT authentication in WebSocket headers
- Rate limiting
- Message encryption
- Session timeout handling

## Troubleshooting

### Connection Issues
- Check CORS configuration matches frontend URL
- Verify WebSocket service is running on correct port
- Check Docker network connectivity

### Message Routing Issues
- Verify `WebSocketSessionInterceptor` is setting Principal
- Check username is included in message payload
- Verify subscription destination matches `@SendToUser` path

### Service Communication Issues
- Verify Customer Support service is accessible
- Check API key is correct
- Verify Docker network allows communication



