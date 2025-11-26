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
import * as API_USERS from '../../user/api/user';
import * as API_DEVICES from '../../device/api/device';
import { tokenUtils } from '../../utils/tokenUtils';
import APIResponseErrorMessage from "../../commons/errorhandling/api-response-error-message";

const rollbackAuthUser = (token, callback) => {
    console.log("[ROLLBACK] Rolling back registration in auth service");
    API_AUTH.rollbackRegistration(token, (result, status, err) => {
        if (status === 204 || status === 200) {
            console.log("[ROLLBACK] Successfully rolled back registration in auth service");
        } else {
            console.error("[ROLLBACK] Failed to rollback registration in auth service:", err);
        }
        if (callback) callback();
    });
};

const rollbackUserManagement = (callback) => {
    console.log("[ROLLBACK] Deleting user from user_management service (self-delete)");
    API_USERS.deleteMe((result, status, err) => {
        if (status === 204 || status === 200) {
            console.log("[ROLLBACK] Successfully deleted user from user_management service");
        } else {
            console.error("[ROLLBACK] Failed to delete user from user_management service:", err);
        }
        if (callback) callback();
    });
};

class Register extends React.Component {

    constructor(props) {
        super(props);
        this.handleSubmit = this.handleSubmit.bind(this);
        this.handleUsernameChange = this.handleUsernameChange.bind(this);
        this.handlePasswordChange = this.handlePasswordChange.bind(this);
        this.handleNameChange = this.handleNameChange.bind(this);
        this.handleBirthdateChange = this.handleBirthdateChange.bind(this);

        this.state = {
            username: '',
            password: '',
            name: '',
            birthdate: '',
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

    handleNameChange(event) {
        this.setState({ name: event.target.value });
    }

    handleBirthdateChange(event) {
        this.setState({ birthdate: event.target.value });
    }

    handleSubmit(event) {
        event.preventDefault();
        
        this.setState({
            error: null,
            errorStatus: 0,
            loading: true
        });

        const registerData = {
            username: this.state.username,
            password: this.state.password,
            role: 'USER'  // All registrations default to USER role
        };

        API_AUTH.register(registerData, (result, status, err) => {
            if (result !== null && (status === 200 || status === 201)) {
                const registrationToken = result.token;
                tokenUtils.setToken(registrationToken);
                
                const user = tokenUtils.getUserFromToken();

                // 1) Create user record in device_management (by username)
                API_DEVICES.createUser(user.username, this.state.name, (deviceResult, deviceStatus, deviceErr) => {
                    if (deviceResult !== null && (deviceStatus === 200 || deviceStatus === 201)) {
                        
                        // 2) Create user profile in user_management (last, by username)
                        const userProfile = {
                            username: user.username,
                            name: this.state.name,
                            birthdate: this.state.birthdate
                        };

                        API_USERS.postUser(userProfile, (userResult, userStatus, userErr) => {
                            if (userResult !== null && (userStatus === 200 || userStatus === 201)) {
                                window.location.href = '/';
                            } else {
                                console.error("[ROLLBACK] User management creation failed, rolling back auth service...");
                                rollbackAuthUser(registrationToken, () => {
                                    tokenUtils.removeToken();
                                    this.setState({
                                        errorStatus: userStatus,
                                        error: userErr || { message: 'User created in auth and device_management, but user_management failed. Auth user has been rolled back.' },
                                        loading: false
                                    });
                                });
                            }
                        });
                    } else {
                        console.error("[ROLLBACK] Device management creation failed, rolling back auth service...");
                        rollbackAuthUser(registrationToken, () => {
                            tokenUtils.removeToken();
                            this.setState({
                                errorStatus: deviceStatus,
                                error: deviceErr || { message: 'User created in auth service, but device_management failed. Auth user has been rolled back.' },
                                loading: false
                            });
                        });
                    }
                });
            } else {
                this.setState({
                    errorStatus: status,
                    error: err || { message: 'Registration failed' },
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
                                <strong>Register New Account</strong>
                            </CardHeader>
                            <CardBody>
                                <div style={{ marginBottom: '15px', padding: '10px', backgroundColor: '#e7f3ff', borderRadius: '4px', border: '1px solid #b3d9ff' }}>
                                    <small style={{ color: '#004085' }}>
                                        <strong>Note:</strong> Registration creates a USER account. Admin accounts can only be created by existing administrators.
                                    </small>
                                </div>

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
                                            placeholder="Enter username"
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
                                            placeholder="Enter password"
                                        />
                                    </FormGroup>

                                    <FormGroup>
                                        <Label for="name">Full Name</Label>
                                        <Input
                                            type="text"
                                            name="name"
                                            id="name"
                                            value={this.state.name}
                                            onChange={this.handleNameChange}
                                            required
                                            disabled={this.state.loading}
                                            placeholder="Enter your full name"
                                        />
                                    </FormGroup>

                                    <FormGroup>
                                        <Label for="birthdate">Birthdate</Label>
                                        <Input
                                            type="date"
                                            name="birthdate"
                                            id="birthdate"
                                            value={this.state.birthdate}
                                            onChange={this.handleBirthdateChange}
                                            required
                                            disabled={this.state.loading}
                                        />
                                    </FormGroup>

                                    <Button
                                        color="success"
                                        type="submit"
                                        block
                                        disabled={this.state.loading}
                                    >
                                        {this.state.loading ? 'Creating Account...' : 'Create Account'}
                                    </Button>
                                </form>

                                <div style={{ marginTop: '15px', textAlign: 'center' }}>
                                    <a href="/login" style={{ color: '#007bff' }}>
                                        Already have an account? Login here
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

export default Register;

