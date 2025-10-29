import React from 'react';
import { Container, Alert, Button } from 'reactstrap';

class Unauthorized extends React.Component {
    render() {
        return (
            <Container style={{ marginTop: '50px' }}>
                <Alert color="danger">
                    <h3>Access Denied</h3>
                    <p>You do not have permission to view this page.</p>
                    <hr />
                    <Button color="primary" onClick={() => window.location.href = '/'}>
                        Go Home
                    </Button>
                </Alert>
            </Container>
        );
    }
}

export default Unauthorized;

