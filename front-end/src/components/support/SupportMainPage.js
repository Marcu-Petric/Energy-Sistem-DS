import React from 'react';
import { Container } from 'reactstrap';
import RuleBasedAIChat from './RuleBasedAIChat';
import AdminChat from './AdminChat';
import { tokenUtils } from '../../utils/tokenUtils';

/**
 * Main Support Page with two chat options:
 * 1. Rule-Based & AI Chat (REST API)
 * 2. Admin Chat (WebSocket)
 */
class SupportMainPage extends React.Component {
    constructor(props) {
        super(props);
        const currentUser = tokenUtils.getUserFromToken();
        this.state = {
            username: currentUser ? currentUser.username : null,
            user: currentUser
        };
    }

    render() {
        const { username, user } = this.state;
        const { chatType } = this.props;

        if (!username) {
            return (
                <Container style={{ marginTop: '20px', textAlign: 'center' }}>
                    <p>Please log in to use customer support.</p>
                </Container>
            );
        }

        // Show the appropriate chat based on route
        if (chatType === 'rule-based-ai') {
            return (
                <Container style={{ marginTop: '20px' }}>
                    <RuleBasedAIChat username={username} />
                </Container>
            );
        }

        if (chatType === 'admin') {
            return (
                <Container style={{ marginTop: '20px' }}>
                    <AdminChat username={username} user={user} />
                </Container>
            );
        }

        // Default: show nothing or redirect (shouldn't happen with new routing)
        return (
            <Container style={{ marginTop: '20px', textAlign: 'center' }}>
                <p>Please select a support option from the menu.</p>
            </Container>
        );
    }
}

export default SupportMainPage;

