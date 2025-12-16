import React from 'react';
import SockJS from 'sockjs-client';
import { Client } from '@stomp/stompjs';

/**
 * Customer Support Chat Component using WebSocket
 * 
 * BEST PRACTICES EXPLAINED:
 * 
 * 1. SockJS + STOMP:
 *    - SockJS: Provides WebSocket-like object with fallback to HTTP polling
 *    - STOMP: Simple protocol for messaging over WebSocket
 *    - This combination works well with Spring's WebSocket support
 * 
 * 2. Connection Management:
 *    - Connect on component mount (componentDidMount)
 *    - Disconnect on component unmount (componentWillUnmount)
 *    - Handle reconnection on errors
 * 
 * 3. Message Format:
 *    - Use consistent message structure (type, content, username)
 *    - Makes it easy to handle different message types
 * 
 * 4. User-Specific Subscriptions:
 *    - Subscribe to "/user/queue/support" for private responses
 *    - Only this user receives responses to their messages
 */
class CustomerSupportChat extends React.Component {
    constructor(props) {
        super(props);
        this.state = {
            messages: [],
            inputMessage: '',
            connected: false,
            connecting: false
        };
        this.stompClient = null;
        this.messagesEndRef = React.createRef();
    }

    componentDidMount() {
        if (!this.props.username) {
            console.warn('Username not provided, cannot connect to WebSocket');
            return;
        }
        this.connectWebSocket();
    }

    componentWillUnmount() {
        this.disconnectWebSocket();
    }

    componentDidUpdate(prevProps, prevState) {
        // Scroll to bottom when new messages arrive
        if (prevState.messages.length !== this.state.messages.length) {
            if (this.messagesEndRef.current) {
                this.messagesEndRef.current.scrollIntoView({ behavior: 'smooth' });
            }
        }
    }

    connectWebSocket = () => {
        this.setState({ connecting: true });
        
        // BEST PRACTICE: Use SockJS for better browser compatibility
        // It automatically falls back to HTTP polling if WebSocket is not available
        // WebSocket goes through Traefik (Type 2: Client-to-Admin communication)
        const socket = new SockJS('http://localhost/ws');
        
        // Create STOMP client
        const client = new Client({
            webSocketFactory: () => socket,
            reconnectDelay: 5000,
            heartbeatIncoming: 4000,
            heartbeatOutgoing: 4000,
            onConnect: () => {
                console.log('WebSocket connected');
                this.setState({ connected: true, connecting: false });
                
                // Subscribe to user-specific queue for support responses
                // BEST PRACTICE: Use "/user/queue/" prefix for private messages
                client.subscribe('/user/queue/support', (message) => {
                    const response = JSON.parse(message.body);
                    this.handleIncomingMessage(response);
                });

                // Subscribe to pong for connection health
                client.subscribe('/user/queue/pong', (message) => {
                    console.log('Received pong:', JSON.parse(message.body));
                });

                // Send welcome message
                this.addSystemMessage('Connected to customer support. How can I help you?');
            },
            onStompError: (frame) => {
                console.error('STOMP error:', frame);
                this.setState({ connected: false, connecting: false });
                this.addSystemMessage('Connection error. Please refresh the page.');
            },
            onWebSocketClose: () => {
                console.log('WebSocket closed');
                this.setState({ connected: false, connecting: false });
            }
        });

        client.activate();
        this.stompClient = client;
    };

    disconnectWebSocket = () => {
        if (this.stompClient) {
            this.stompClient.deactivate();
            this.stompClient = null;
        }
        this.setState({ connected: false });
    };

    handleIncomingMessage = (message) => {
        this.setState(prevState => ({
            messages: [...prevState.messages, {
                id: Date.now(),
                type: message.type,
                content: message.content,
                username: message.username || 'Support',
                timestamp: message.timestamp,
                responseType: message.data // AI or RULE_BASED
            }]
        }));
    };

    addSystemMessage = (content) => {
        this.setState(prevState => ({
            messages: [...prevState.messages, {
                id: Date.now(),
                type: 'SYSTEM',
                content: content,
                username: 'System',
                timestamp: Date.now()
            }]
        }));
    };

    sendMessage = () => {
        if (!this.state.inputMessage.trim() || !this.state.connected) {
            return;
        }

        const message = {
            type: 'SUPPORT_MESSAGE',
            content: this.state.inputMessage.trim(),
            username: this.props.username,
            timestamp: Date.now()
        };

        // BEST PRACTICE: Send to "/app/support" which maps to @MessageMapping("/support")
        if (this.stompClient && this.stompClient.connected) {
            this.stompClient.publish({
                destination: '/app/support',
                body: JSON.stringify(message)
            });

            // Add user message to chat
            this.setState(prevState => ({
                messages: [...prevState.messages, {
                    id: Date.now(),
                    type: 'USER_MESSAGE',
                    content: this.state.inputMessage.trim(),
                    username: this.props.username,
                    timestamp: Date.now()
                }],
                inputMessage: ''
            }));
        } else {
            this.addSystemMessage('Not connected. Please wait...');
        }
    };

    handleKeyPress = (e) => {
        if (e.key === 'Enter' && !e.shiftKey) {
            e.preventDefault();
            this.sendMessage();
        }
    };

    handleInputChange = (e) => {
        this.setState({ inputMessage: e.target.value });
    };

    render() {
        const { messages, inputMessage, connected, connecting } = this.state;
        const { username } = this.props;

        return (
            <div style={{ 
                display: 'flex', 
                flexDirection: 'column', 
                height: '600px',
                border: '1px solid #ddd',
                borderRadius: '8px',
                overflow: 'hidden'
            }}>
                {/* Header */}
                <div style={{ 
                    padding: '15px', 
                    backgroundColor: '#007bff', 
                    color: 'white',
                    display: 'flex',
                    justifyContent: 'space-between',
                    alignItems: 'center'
                }}>
                    <h5 style={{ margin: 0 }}>Customer Support Chat</h5>
                    <div style={{ fontSize: '12px' }}>
                        {connecting && <span>Connecting...</span>}
                        {connected && <span style={{ color: '#90EE90' }}>● Connected</span>}
                        {!connected && !connecting && <span style={{ color: '#ffcccb' }}>● Disconnected</span>}
                    </div>
                </div>

                {/* Messages Area */}
                <div style={{ 
                    flex: 1, 
                    overflowY: 'auto', 
                    padding: '15px',
                    backgroundColor: '#f9f9f9'
                }}>
                    {messages.map((msg) => (
                        <div 
                            key={msg.id}
                            style={{
                                marginBottom: '15px',
                                display: 'flex',
                                flexDirection: msg.type === 'USER_MESSAGE' ? 'row-reverse' : 'row'
                            }}
                        >
                            <div style={{
                                maxWidth: '70%',
                                padding: '10px 15px',
                                borderRadius: '18px',
                                backgroundColor: msg.type === 'USER_MESSAGE' ? '#007bff' : 
                                               msg.type === 'SYSTEM' ? '#e9ecef' : '#ffffff',
                                color: msg.type === 'USER_MESSAGE' ? 'white' : 'black',
                                boxShadow: '0 1px 2px rgba(0,0,0,0.1)'
                            }}>
                                <div style={{ 
                                    fontSize: '12px', 
                                    fontWeight: 'bold',
                                    marginBottom: '5px',
                                    opacity: 0.8
                                }}>
                                    {msg.username}
                                    {msg.responseType && (
                                        <span style={{ 
                                            marginLeft: '8px',
                                            fontSize: '10px',
                                            padding: '2px 6px',
                                            borderRadius: '10px',
                                            backgroundColor: msg.responseType === 'AI' ? '#28a745' : '#ffc107',
                                            color: 'white'
                                        }}>
                                            {msg.responseType}
                                        </span>
                                    )}
                                </div>
                                <div>{msg.content}</div>
                            </div>
                        </div>
                    ))}
                    <div ref={this.messagesEndRef} />
                </div>

                {/* Input Area */}
                <div style={{ 
                    padding: '15px', 
                    borderTop: '1px solid #ddd',
                    backgroundColor: 'white',
                    display: 'flex',
                    gap: '10px'
                }}>
                    <input
                        type="text"
                        value={inputMessage}
                        onChange={this.handleInputChange}
                        onKeyPress={this.handleKeyPress}
                        placeholder={connected ? "Type your message..." : "Connecting..."}
                        disabled={!connected}
                        style={{
                            flex: 1,
                            padding: '10px',
                            border: '1px solid #ddd',
                            borderRadius: '20px',
                            outline: 'none'
                        }}
                    />
                    <button
                        onClick={this.sendMessage}
                        disabled={!connected || !inputMessage.trim()}
                        style={{
                            padding: '10px 20px',
                            backgroundColor: connected ? '#007bff' : '#ccc',
                            color: 'white',
                            border: 'none',
                            borderRadius: '20px',
                            cursor: connected ? 'pointer' : 'not-allowed'
                        }}
                    >
                        Send
                    </button>
                </div>
            </div>
        );
    }
}

export default CustomerSupportChat;

