import React from 'react';
import {
    Button,
    Card,
    CardHeader,
    CardBody,
    Col,
    Row,
    FormGroup,
    Label,
    Input,
    Container
} from 'reactstrap';
import * as API_AUTH from '../../user/api/auth';
import { tokenUtils } from '../../utils/tokenUtils';
import APIResponseErrorMessage from "../../commons/errorhandling/api-response-error-message";

class Login extends React.Component {

    constructor(props) {
        super(props);
        this.handleSubmit = this.handleSubmit.bind(this);
        this.handleUsernameChange = this.handleUsernameChange.bind(this);
        this.handlePasswordChange = this.handlePasswordChange.bind(this);

        this.state = {
            username: '',
            password: '',
            error: null,
            errorStatus: 0,
            loading: false
        };
    }

    handleUsernameChange(event) {
        this.setState({ username: event.target.value });
    }

    handlePasswordChange(event) {
        this.setState({ password: event.target.value });
    }

    handleSubmit(event) {
        event.preventDefault();
        
        this.setState({
            error: null,
            errorStatus: 0,
            loading: true
        });

        const credentials = {
            username: this.state.username,
            password: this.state.password
        };

        API_AUTH.login(credentials, (result, status, err) => {
            if (result !== null && status === 200) {
                if (result.token) {
                    tokenUtils.setToken(result.token);
                    window.location.href = '/';
                } else {
                    this.setState({
                        error: { message: 'No token received from server' },
                        errorStatus: 500,
                        loading: false
                    });
                }
            } else {
                // Error handling
                this.setState({
                    errorStatus: status,
                    error: err || { message: 'Login failed' },
                    loading: false
                });
            }
        });
    }

    render() {
        return (
            <Container style={{ marginTop: '50px' }}>
                <Row className="justify-content-center">
                    <Col md="6">
                        <Card>
                            <CardHeader>
                                <strong>Login</strong>
                            </CardHeader>
                            <CardBody>
                                {this.state.errorStatus > 0 && 
                                    <APIResponseErrorMessage 
                                        errorStatus={this.state.errorStatus} 
                                        error={this.state.error}
                                    />
                                }

                                <form onSubmit={this.handleSubmit}>
                                    <FormGroup>
                                        <Label for="username">Username</Label>
                                        <Input
                                            type="text"
                                            name="username"
                                            id="username"
                                            value={this.state.username}
                                            onChange={this.handleUsernameChange}
                                            required
                                            disabled={this.state.loading}
                                        />
                                    </FormGroup>

                                    <FormGroup>
                                        <Label for="password">Password</Label>
                                        <Input
                                            type="password"
                                            name="password"
                                            id="password"
                                            value={this.state.password}
                                            onChange={this.handlePasswordChange}
                                            required
                                            disabled={this.state.loading}
                                        />
                                    </FormGroup>

                                    <Button
                                        color="primary"
                                        type="submit"
                                        block
                                        disabled={this.state.loading}
                                    >
                                        {this.state.loading ? 'Logging in...' : 'Login'}
                                    </Button>
                                </form>

                                <div style={{ marginTop: '15px', textAlign: 'center' }}>
                                    <small style={{ color: '#6c757d' }}>
                                        Test: admin/admin (ADMIN) or user/user (USER)
                                    </small>
                                </div>

                                <div style={{ marginTop: '10px', textAlign: 'center' }}>
                                    <a href="/register" style={{ color: '#007bff' }}>
                                        Don't have an account? Register here
                                    </a>
                                </div>
                            </CardBody>
                        </Card>
                    </Col>
                </Row>
            </Container>
        );
    }
}

export default Login;
