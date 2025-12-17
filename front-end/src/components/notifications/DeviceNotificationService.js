import React from 'react';
import SockJS from 'sockjs-client';
import { Client } from '@stomp/stompjs';
import { tokenUtils } from '../../utils/tokenUtils';

/**
 * Device Notification Service Component
 * Connects to WebSocket when user logs in and listens for overconsumption notifications
 */
class DeviceNotificationService extends React.Component {
    constructor(props) {
        super(props);
        this.state = {
            notifications: [],
            connected: false
        };
        this.stompClient = null;
        this.connecting = false; // Track if we're currently trying to connect
    }

    componentDidMount() {
        this.checkAndConnect();
        // Check periodically in case user logs in after component mounts
        // Increased interval to 5 seconds to avoid too frequent checks
        this.connectionCheckInterval = setInterval(() => {
            this.checkAndConnect();
        }, 5000);
    }

    componentWillUnmount() {
        if (this.connectionCheckInterval) {
            clearInterval(this.connectionCheckInterval);
        }
        this.disconnectWebSocket();
    }

    checkAndConnect = () => {
        const user = tokenUtils.getUserFromToken();
        if (user && user.username) {
            // Connect if not connected and not already connecting
            if (!this.state.connected && !this.connecting) {
                // Disconnect old client if it exists but isn't connected
                if (this.stompClient) {
                    console.log('Cleaning up old WebSocket client');
                    this.disconnectWebSocket();
                }
                console.log('User logged in, connecting WebSocket for notifications');
                this.connecting = true;
                this.connectWebSocket(user.username);
            }
        } else {
            // User logged out, disconnect
            if (this.state.connected || this.stompClient) {
                console.log('User logged out, disconnecting WebSocket');
                this.disconnectWebSocket();
            }
            this.connecting = false;
        }
    }

    connectWebSocket = (username) => {
        console.log('Connecting to notification WebSocket for user:', username);
        
        const socket = new SockJS('http://localhost/ws');
        
        const client = new Client({
            webSocketFactory: () => socket,
            reconnectDelay: 5000,
            heartbeatIncoming: 4000,
            heartbeatOutgoing: 4000,
            connectHeaders: {
                'username': username  // Send username in connect headers
            },
            onConnect: () => {
                console.log('✅ Notification WebSocket connected for user:', username);
                this.setState({ connected: true });
                this.connecting = false; // Connection successful, clear connecting flag
                
                // Send a message to register username with the server
                client.publish({
                    destination: '/app/register-notifications',
                    body: JSON.stringify({ username: username })
                });
                console.log('📤 Sent registration message for username:', username);
                
                // Subscribe to user-specific notifications topic (same approach as chat!)
                // Format: /topic/notifications/{username} - simple broadcast, works like /topic/admin-chat
                const userTopic = `/topic/notifications/${username}`;
                const subscription = client.subscribe(userTopic, (message) => {
                    console.log('📨 Received notification message:', message.body);
                    try {
                        const notification = JSON.parse(message.body);
                        console.log('✅ Parsed notification:', notification);
                        this.handleNotification(notification);
                    } catch (e) {
                        console.error('❌ Failed to parse notification:', e, message.body);
                    }
                });
                console.log('📡 Subscribed to', userTopic, 'for user:', username);
            },
            onStompError: (frame) => {
                console.error('STOMP error:', frame);
                this.setState({ connected: false });
                this.connecting = false; // Clear connecting flag on error
            },
            onWebSocketClose: () => {
                console.log('⚠️ Notification WebSocket closed - will attempt to reconnect');
                this.setState({ connected: false });
                this.connecting = false; // Clear connecting flag
                // Clear the client reference so we can reconnect
                this.stompClient = null;
            },
            onDisconnect: () => {
                console.log('⚠️ STOMP client disconnected');
                this.setState({ connected: false });
                this.connecting = false; // Clear connecting flag
                this.stompClient = null;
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
        this.connecting = false; // Clear connecting flag
    };

    handleNotification = (notification) => {
        console.log('🔔 Handling notification:', notification);
        
        // Add notification to state
        this.setState(prevState => ({
            notifications: [...prevState.notifications, notification]
        }));

        // Show simple alert/notification
        const message = notification.message || `Device ${notification.deviceSerial} exceeded consumption: ${notification.consumptionValue}`;
        alert(`⚠️ Overconsumption Alert!\n\n${message}`);
    };

    render() {
        // This component doesn't render anything visible
        // It just handles WebSocket connections and shows alerts
        return null;
    }
}

export default DeviceNotificationService;

