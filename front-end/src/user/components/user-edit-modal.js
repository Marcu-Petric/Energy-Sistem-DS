import React from 'react';
import {
    Button,
    Modal,
    ModalHeader,
    ModalBody,
    ModalFooter,
    FormGroup,
    Label,
    Input,
    Row,
    Col
} from 'reactstrap';
import * as API_USERS from '../api/user';
import APIResponseErrorMessage from "../../commons/errorhandling/api-response-error-message";

class UserEditModal extends React.Component {

    constructor(props) {
        super(props);
        this.handleUpdate = this.handleUpdate.bind(this);
        this.handleDelete = this.handleDelete.bind(this);
        this.handleChange = this.handleChange.bind(this);

        this.state = {
            name: props.user ? props.user.name : '',
            errorStatus: 0,
            error: null,
            loading: false
        };
    }

    componentDidUpdate(prevProps) {
        // Update state if user prop changes
        if (this.props.user && this.props.user !== prevProps.user) {
            this.setState({
                name: this.props.user.name,
                errorStatus: 0,
                error: null
            });
        }
    }

    handleChange(event) {
        this.setState({ name: event.target.value });
    }

    handleUpdate() {
        this.setState({ loading: true, errorStatus: 0, error: null });

        const updateNameDTO = {
            name: this.state.name
        };

        const userId = this.props.user.id;

        API_USERS.updateUserName(userId, updateNameDTO, (result, status, err) => {
            if (result !== null && status === 200) {
                this.setState({ loading: false });
                if (this.props.onUpdate) {
                    this.props.onUpdate();
                }
                this.props.toggle();
            } else {
                this.setState({
                    errorStatus: status,
                    error: err,
                    loading: false
                });
            }
        });
    }

    handleDelete() {
        const userName = this.props.user.name;
        if (!window.confirm(`Are you sure you want to delete user "${userName}"?\n\nThis action cannot be undone.`)) {
            return;
        }

        this.setState({ loading: true, errorStatus: 0, error: null });

        const userId = this.props.user.id;

        API_USERS.deleteUser({ id: '/' + userId }, (result, status, err) => {
            if (status === 204 || status === 200) {
                this.setState({ loading: false });
                if (this.props.onDelete) {
                    this.props.onDelete();
                }
                this.props.toggle();
            } else {
                this.setState({
                    errorStatus: status,
                    error: err,
                    loading: false
                });
            }
        });
    }

    render() {
        const { user, isOpen, toggle } = this.props;

        if (!user) return null;

        return (
            <Modal isOpen={isOpen} toggle={toggle} size="md">
                <ModalHeader toggle={toggle}>
                    Edit / Delete User: {user.name}
                </ModalHeader>
                <ModalBody>
                    {this.state.errorStatus > 0 && 
                        <APIResponseErrorMessage 
                            errorStatus={this.state.errorStatus} 
                            error={this.state.error}
                        />
                    }

                    <FormGroup>
                        <Label for="userId">User ID</Label>
                        <Input
                            type="text"
                            id="userId"
                            value={user.id}
                            disabled
                            readOnly
                        />
                        <small className="form-text text-muted">
                            (ID cannot be changed)
                        </small>
                    </FormGroup>

                    <FormGroup>
                        <Label for="birthdate">Birthdate</Label>
                        <Input
                            type="text"
                            id="birthdate"
                            value={user.birthdate}
                            disabled
                            readOnly
                        />
                        <small className="form-text text-muted">
                            (Birthdate cannot be changed)
                        </small>
                    </FormGroup>

                    <FormGroup>
                        <Label for="userName">Name *</Label>
                        <Input
                            type="text"
                            id="userName"
                            value={this.state.name}
                            onChange={this.handleChange}
                            required
                            disabled={this.state.loading}
                            placeholder="Enter user's full name"
                        />
                    </FormGroup>
                </ModalBody>
                <ModalFooter>
                    <Row style={{width: '100%'}}>
                        <Col>
                            <Button 
                                color="danger" 
                                onClick={this.handleDelete}
                                disabled={this.state.loading}
                            >
                                {this.state.loading ? 'Deleting...' : 'Delete User'}
                            </Button>
                        </Col>
                        <Col style={{textAlign: 'right'}}>
                            <Button 
                                color="secondary" 
                                onClick={toggle}
                                disabled={this.state.loading}
                                style={{marginRight: '10px'}}
                            >
                                Cancel
                            </Button>
                            <Button 
                                color="primary" 
                                onClick={this.handleUpdate}
                                disabled={this.state.loading}
                            >
                                {this.state.loading ? 'Updating...' : 'Update Name'}
                            </Button>
                        </Col>
                    </Row>
                </ModalFooter>
            </Modal>
        );
    }
}

export default UserEditModal;

