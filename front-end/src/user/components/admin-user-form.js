import React from 'react';
import {
    Button,
    Card,
    CardBody,
    Col,
    Row,
    FormGroup,
    Label,
    Input,
    Modal,
    ModalHeader,
    ModalBody
} from 'reactstrap';
import * as API_AUTH from '../api/auth';
import * as API_USERS from '../api/user';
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

class AdminUserForm extends React.Component {

    constructor(props) {
        super(props);
        this.toggleModal = this.toggleModal.bind(this);
        this.handleSubmit = this.handleSubmit.bind(this);
        this.handleUsernameChange = this.handleUsernameChange.bind(this);
        this.handlePasswordChange = this.handlePasswordChange.bind(this);
        this.handleRoleChange = this.handleRoleChange.bind(this);
        this.handleNameChange = this.handleNameChange.bind(this);
        this.handleBirthdateChange = this.handleBirthdateChange.bind(this);

        this.state = {
            isOpen: false,
            username: '',
            password: '',
            role: 'USER',
            name: '',
            birthdate: '',
            error: null,
            errorStatus: 0,
            loading: false
        };
    }

    toggleModal() {
        this.setState({
            isOpen: !this.state.isOpen,
            // Reset form when closing
            username: '',
            password: '',
            role: 'USER',
            name: '',
            birthdate: '',
            error: null,
            errorStatus: 0,
            loading: false
        });
    }

    handleUsernameChange(event) {
        this.setState({ username: event.target.value });
    }

    handlePasswordChange(event) {
        this.setState({ password: event.target.value });
    }

    handleRoleChange(event) {
        this.setState({ role: event.target.value });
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
            role: this.state.role
        };

        API_AUTH.register(registerData, (result, status, err) => {
            if (result !== null && (status === 200 || status === 201)) {
                const newUserToken = result.token;
                const decoded = tokenUtils.decodeToken(newUserToken);
                const newUserId = decoded.sub;
                
                const userProfile = {
                    id: newUserId,
                    name: this.state.name,
                    birthdate: this.state.birthdate
                };
                
                API_USERS.postUser(userProfile, (userResult, userStatus, userErr) => {
                    if (userResult !== null && (userStatus === 200 || userStatus === 201)) {
                        API_DEVICES.createUser(newUserId, (deviceResult, deviceStatus, deviceErr) => {
                            if (deviceResult !== null && (deviceStatus === 200 || deviceStatus === 201)) {
                                this.setState({
                                    loading: false,
                                    isOpen: false,
                                    username: '',
                                    password: '',
                                    role: 'USER',
                                    name: '',
                                    birthdate: '',
                                    error: null,
                                    errorStatus: 0
                                });
                                if (this.props.reloadHandler) {
                                    this.props.reloadHandler();
                                }
                            } else {
                                console.error("[ROLLBACK] Device management creation failed, rolling back all services...");
                                const tempToken = result.token;
                                tokenUtils.setToken(tempToken);
                                rollbackUserManagement(() => {
                                    rollbackAuthUser(newUserToken, () => {
                                        tokenUtils.removeToken();
                                        this.setState({
                                            errorStatus: deviceStatus || userStatus,
                                            error: deviceErr || { message: 'User created in auth and user_management, but device_management failed. All changes have been rolled back.' },
                                            loading: false
                                        });
                                    });
                                });
                            }
                        });
                    } else {
                        console.error("[ROLLBACK] User management creation failed, rolling back auth service...");
                        rollbackAuthUser(newUserToken, () => {
                            this.setState({
                                errorStatus: userStatus,
                                error: userErr || { message: 'User created in auth service, but user_management failed. User has been rolled back.' },
                                loading: false
                            });
                        });
                    }
                });
            } else {
                this.setState({
                    errorStatus: status,
                    error: err || { message: 'User creation failed' },
                    loading: false
                });
            }
        });
    }

    render() {
        return (
            <div>
                <Button color="success" onClick={this.toggleModal}>
                    Create New User
                </Button>

                <Modal isOpen={this.state.isOpen} toggle={this.toggleModal} size="lg">
                    <ModalHeader toggle={this.toggleModal}>
                        Create New User (Admin Panel)
                    </ModalHeader>
                    <ModalBody>
                        <Card>
                            <CardBody>
                                {this.state.errorStatus > 0 && 
                                    <APIResponseErrorMessage 
                                        errorStatus={this.state.errorStatus} 
                                        error={this.state.error}
                                    />
                                }

                                <form onSubmit={this.handleSubmit}>
                                    <Row>
                                        <Col md={6}>
                                            <FormGroup>
                                                <Label for="username">Username *</Label>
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
                                        </Col>

                                        <Col md={6}>
                                            <FormGroup>
                                                <Label for="password">Password *</Label>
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
                                        </Col>
                                    </Row>

                                    <Row>
                                        <Col md={6}>
                                            <FormGroup>
                                                <Label for="name">Full Name *</Label>
                                                <Input
                                                    type="text"
                                                    name="name"
                                                    id="name"
                                                    value={this.state.name}
                                                    onChange={this.handleNameChange}
                                                    required
                                                    disabled={this.state.loading}
                                                    placeholder="Enter full name"
                                                />
                                            </FormGroup>
                                        </Col>

                                        <Col md={6}>
                                            <FormGroup>
                                                <Label for="birthdate">Birthdate *</Label>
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
                                        </Col>
                                    </Row>

                                    <FormGroup>
                                        <Label for="role">Role *</Label>
                                        <Input
                                            type="select"
                                            name="role"
                                            id="role"
                                            value={this.state.role}
                                            onChange={this.handleRoleChange}
                                            disabled={this.state.loading}
                                        >
                                            <option value="USER">USER</option>
                                            <option value="ADMIN">ADMIN</option>
                                        </Input>
                                        <small className="form-text text-muted">
                                            Select ADMIN to create an administrator account
                                        </small>
                                    </FormGroup>

                                    <Row>
                                        <Col sm={{size: 4, offset: 8}}>
                                            <Button
                                                color="primary"
                                                type="submit"
                                                block
                                                disabled={this.state.loading}
                                            >
                                                {this.state.loading ? 'Creating...' : 'Create User'}
                                            </Button>
                                        </Col>
                                    </Row>
                                </form>
                            </CardBody>
                        </Card>
                    </ModalBody>
                </Modal>
            </div>
        );
    }
}

export default AdminUserForm;

