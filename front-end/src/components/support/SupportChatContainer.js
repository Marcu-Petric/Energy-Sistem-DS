import React from 'react';
import CustomerSupportChat from './CustomerSupportChat';
import { tokenUtils } from '../../utils/tokenUtils';

/**
 * Container component that gets username from token and passes it to chat
 */
class SupportChatContainer extends React.Component {
    constructor(props) {
        super(props);
        const currentUser = tokenUtils.getUserFromToken();
        this.state = {
            username: currentUser ? currentUser.username : null
        };
    }

    render() {
        const { username } = this.state;

        if (!username) {
            return (
                <div style={{ padding: '20px', textAlign: 'center' }}>
                    <p>Please log in to use customer support chat.</p>
                </div>
            );
        }

        return (
            <div style={{ padding: '20px', maxWidth: '800px', margin: '0 auto' }}>
                <CustomerSupportChat username={username} />
            </div>
        );
    }
}

export default SupportChatContainer;

