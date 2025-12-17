import React from 'react';
import SockJS from 'sockjs-client';
import { Client } from '@stomp/stompjs';
import { tokenUtils } from '../../utils/tokenUtils';

class DeviceNotificationService extends React.Component {
    constructor(props) {
        super(props);
        this.state = {
            notifications: [],
            connected: false
        };
        this.stompClient = null;
        this.connecting = false;
    }

    componentDidMount() {
        this.checkAndConnect();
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
            if (!this.state.connected && !this.connecting) {
                if (this.stompClient) {
                    console.log('Cleaning up old WebSocket client');
                    this.disconnectWebSocket();
                }
                console.log('User logged in, connecting WebSocket for notifications');
                this.connecting = true;
                this.connectWebSocket(user.username);
            }
        } else {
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
                'username': username
            },
            onConnect: () => {
                console.log('✅ Notification WebSocket connected for user:', username);
                this.setState({ connected: true });
                this.connecting = false;
                
                client.publish({
                    destination: '/app/register-notifications',
                    body: JSON.stringify({ username: username })
                });
                console.log('📤 Sent registration message for username:', username);
                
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
                this.connecting = false;
            },
            onWebSocketClose: () => {
                console.log('⚠️ Notification WebSocket closed - will attempt to reconnect');
                this.setState({ connected: false });
                this.connecting = false;
                this.stompClient = null;
            },
            onDisconnect: () => {
                console.log('⚠️ STOMP client disconnected');
                this.setState({ connected: false });
                this.connecting = false;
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
        this.connecting = false;
    };

    handleNotification = (notification) => {
        console.log('🔔 Handling notification:', notification);
        
        this.setState(prevState => ({
            notifications: [...prevState.notifications, notification]
        }));

        const message = notification.message || `Device ${notification.deviceSerial} exceeded consumption: ${notification.consumptionValue}`;
        alert(`⚠️ Overconsumption Alert!\n\n${message}`);
    };

    render() {
        return null;
    }
}

export default DeviceNotificationService;

