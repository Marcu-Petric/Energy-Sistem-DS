import React from 'react';
import SockJS from 'sockjs-client';
import { Client } from '@stomp/stompjs';

/**
 * Admin Chat Component (Type 2)
 * Uses WebSocket for real-time admin-user communication
 * - Group chat: all messages broadcast to all connected clients
 * - Users can send messages to admins
 * - Admins can respond to users
 */
class AdminChat extends React.Component {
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
        
        // Connect to WebSocket through Traefik
        const socket = new SockJS('http://localhost/ws');
        
        // Create STOMP client
        const client = new Client({
            webSocketFactory: () => socket,
            reconnectDelay: 5000,
            heartbeatIncoming: 4000,
            heartbeatOutgoing: 4000,
            onConnect: () => {
                console.log('WebSocket connected for admin chat');
                this.setState({ connected: true, connecting: false });
                
                // Subscribe to group chat topic - receives all messages
                client.subscribe('/topic/admin-chat', (message) => {
                    const data = JSON.parse(message.body);
                    this.handleIncomingMessage(data);
                });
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
        // Don't add duplicate messages (avoid adding our own sent messages twice)
        // The backend broadcasts all messages, so we'll receive our own
        this.setState(prevState => {
            // Check if message already exists (simple duplicate check)
            const isDuplicate = prevState.messages.some(
                msg => msg.timestamp === message.timestamp && 
                       msg.content === message.content &&
                       msg.username === message.username
            );
            
            if (isDuplicate) {
                return prevState;
            }

            return {
                messages: [...prevState.messages, {
                    id: Date.now(),
                    type: message.type,
                    content: message.content,
                    username: message.username,
                    role: message.role,
                    timestamp: message.timestamp
                }]
            };
        });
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

        // Get user role from token
        const user = this.props.user || {};
        const userRole = user.role || 'USER';
        
        // Determine message type based on role
        const messageType = userRole === 'ADMIN' ? 'ADMIN_MESSAGE' : 'USER_MESSAGE';

        const message = {
            type: messageType,
            content: this.state.inputMessage.trim(),
            username: this.props.username,
            role: userRole,
            timestamp: Date.now()
        };

        // Send to admin chat endpoint
        if (this.stompClient && this.stompClient.connected) {
            this.stompClient.publish({
                destination: '/app/admin-chat',
                body: JSON.stringify(message)
            });

            // Clear input - message will appear when broadcast from server
            this.setState({ inputMessage: '' });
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
        const { username, user } = this.props;
        const userRole = user ? user.role : 'USER';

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
                    <h5 style={{ margin: 0 }}>
                        Admin Chat {userRole === 'ADMIN' && <span style={{ fontSize: '12px' }}>(Admin Mode)</span>}
                    </h5>
                </div>

                {/* Messages Area */}
                <div style={{ 
                    flex: 1, 
                    overflowY: 'auto', 
                    padding: '15px',
                    backgroundColor: '#f9f9f9'
                }}>
                    {messages.length === 0 && (
                        <div style={{ 
                            textAlign: 'center', 
                            color: '#666', 
                            marginTop: '50%',
                            transform: 'translateY(-50%)'
                        }}>
                            <p>No messages yet.</p>
                        </div>
                    )}
                    {messages.map((msg) => (
                        <div 
                            key={msg.id}
                            style={{
                                marginBottom: '15px',
                                display: 'flex',
                                flexDirection: (msg.type === 'USER_MESSAGE' || msg.type === 'ADMIN_MESSAGE') && 
                                             msg.username === username ? 'row-reverse' : 'row'
                            }}
                        >
                            <div style={{
                                maxWidth: '70%',
                                padding: '10px 15px',
                                borderRadius: '18px',
                                backgroundColor: msg.type === 'USER_MESSAGE' && msg.username === username ? '#007bff' :
                                               msg.type === 'ADMIN_MESSAGE' ? '#007bff' :
                                               msg.type === 'SYSTEM' ? '#e9ecef' : '#ffffff',
                                color: (msg.type === 'USER_MESSAGE' && msg.username === username) || 
                                       msg.type === 'ADMIN_MESSAGE' ? 'white' : 'black',
                                boxShadow: '0 1px 2px rgba(0,0,0,0.1)'
                            }}>
                                <div style={{ 
                                    fontSize: '12px', 
                                    fontWeight: 'bold',
                                    marginBottom: '5px',
                                    opacity: 0.8
                                }}>
                                    {msg.username}
                                    {msg.role && (
                                        <span style={{ 
                                            marginLeft: '8px',
                                            fontSize: '10px',
                                            padding: '2px 6px',
                                            borderRadius: '10px',
                                            backgroundColor: msg.role === 'ADMIN' ? '#007bff' : '#6c757d',
                                            color: 'white'
                                        }}>
                                            {msg.role}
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

export default AdminChat;

