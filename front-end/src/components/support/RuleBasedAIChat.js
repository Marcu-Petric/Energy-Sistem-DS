import React from 'react';

/**
 * Rule-Based and AI Chat Component (Type 1)
 * Uses REST API to communicate with customer support service
 * - Rule-based responses for exact keyword matches
 * - AI responses (Gemini) for other messages
 */
class RuleBasedAIChat extends React.Component {
    constructor(props) {
        super(props);
        this.state = {
            messages: [],
            inputMessage: '',
            loading: false
        };
        this.messagesEndRef = React.createRef();
    }

    componentDidUpdate(prevProps, prevState) {
        // Scroll to bottom when new messages arrive
        if (prevState.messages.length !== this.state.messages.length) {
            if (this.messagesEndRef.current) {
                this.messagesEndRef.current.scrollIntoView({ behavior: 'smooth' });
            }
        }
    }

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

    sendMessage = async () => {
        if (!this.state.inputMessage.trim() || this.state.loading) {
            return;
        }

        const userMessage = this.state.inputMessage.trim();
        
        // Add user message to chat immediately
        this.setState(prevState => ({
            messages: [...prevState.messages, {
                id: Date.now(),
                type: 'USER_MESSAGE',
                content: userMessage,
                username: this.props.username,
                timestamp: Date.now()
            }],
            inputMessage: '',
            loading: true
        }));

        try {
            // Get JWT token for authentication
            const token = localStorage.getItem('jwt_token');
            
            const response = await fetch('http://localhost/api/support', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify({
                    message: userMessage
                })
            });

            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }

            const data = await response.json();

            // Add response message to chat
            this.setState(prevState => ({
                messages: [...prevState.messages, {
                    id: Date.now(),
                    type: 'SUPPORT_RESPONSE',
                    content: data.response,
                    username: 'Support Bot',
                    timestamp: Date.now(),
                    responseType: data.responseType // AI or RULE_BASED
                }],
                loading: false
            }));

        } catch (error) {
            console.error('Error sending message:', error);
            this.addSystemMessage('Error: Could not send message. Please try again.');
            this.setState({ loading: false });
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
        const { messages, inputMessage, loading } = this.state;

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
                    backgroundColor: '#28a745', 
                    color: 'white',
                    display: 'flex',
                    justifyContent: 'space-between',
                    alignItems: 'center'
                }}>
                    <h5 style={{ margin: 0 }}>Rule-Based & AI Support</h5>
                    <div style={{ fontSize: '12px' }}>
                        {loading && <span>Processing...</span>}
                    </div>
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
                            <p>Start a conversation! I can help with devices, accounts, or general questions.</p>
                            <p style={{ fontSize: '12px', marginTop: '10px' }}>
                                Try keywords: "hello", "device", "account", "help" for rule-based responses
                            </p>
                        </div>
                    )}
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
                                backgroundColor: msg.type === 'USER_MESSAGE' ? '#28a745' : 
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
                                            backgroundColor: msg.responseType === 'AI' ? '#007bff' : '#ffc107',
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
                        placeholder={loading ? "Processing..." : "Type your message..."}
                        disabled={loading}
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
                        disabled={loading || !inputMessage.trim()}
                        style={{
                            padding: '10px 20px',
                            backgroundColor: loading ? '#ccc' : '#28a745',
                            color: 'white',
                            border: 'none',
                            borderRadius: '20px',
                            cursor: loading ? 'not-allowed' : 'pointer'
                        }}
                    >
                        Send
                    </button>
                </div>
            </div>
        );
    }
}

export default RuleBasedAIChat;

