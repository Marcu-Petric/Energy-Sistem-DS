import React from 'react';
import {
    Button,
    Col,
    Row,
    FormGroup,
    Label,
    Input
} from 'reactstrap';
import * as API_DEVICES from '../api/device';
import { tokenUtils } from '../../utils/tokenUtils';
import APIResponseErrorMessage from "../../commons/errorhandling/api-response-error-message";

class DeviceForm extends React.Component {

    constructor(props) {
        super(props);
        this.handleSubmit = this.handleSubmit.bind(this);
        this.handleChange = this.handleChange.bind(this);

        // Get current user's ID from token
        const currentUser = tokenUtils.getUserFromToken();
        const currentUserId = currentUser ? currentUser.id : '';

        this.state = {
            name: '',
            maximumConsumption: '',
            userId: currentUserId, // Default to current user's ID
            errorStatus: 0,
            error: null,
            loading: false
        };
    }

    handleChange(event) {
        const { name, value } = event.target;
        this.setState({ [name]: value });
    }

    handleSubmit(event) {
        event.preventDefault();
        
        this.setState({ loading: true, errorStatus: 0, error: null });

        const currentUser = tokenUtils.getUserFromToken();

        if (this.props.isAdmin) {
            const deviceData = {
                userId: this.state.userId,
                name: this.state.name,
                maximumConsumption: parseFloat(this.state.maximumConsumption)
            };

            API_DEVICES.createDevice(deviceData, (result, status, err) => {
                this.handleCreateResponse(result, status, err, currentUser);
            });
        } else {
            const deviceData = {
                name: this.state.name,
                maximumConsumption: parseFloat(this.state.maximumConsumption)
            };

            API_DEVICES.createMyDevice(deviceData, (result, status, err) => {
                this.handleCreateResponse(result, status, err, currentUser);
            });
        }
    }

    handleCreateResponse(result, status, err, currentUser) {
        if (result !== null && (status === 200 || status === 201)) {
            this.setState({
                name: '',
                maximumConsumption: '',
                userId: currentUser ? currentUser.id : '',
                loading: false
            });
            
            if (this.props.reloadHandler) {
                this.props.reloadHandler();
            }
        } else{
            this.setState({
                errorStatus: status,
                error: err,
                loading: false
            });
        }
    }

    render() {
        return (
            <div>
                {this.state.errorStatus > 0 && 
                    <APIResponseErrorMessage 
                        errorStatus={this.state.errorStatus} 
                        error={this.state.error}
                    />
                }

                <form onSubmit={this.handleSubmit}>
                    <FormGroup>
                        <Label for="name">Device Name *</Label>
                        <Input
                            type="text"
                            name="name"
                            id="name"
                            placeholder="Enter device name"
                            value={this.state.name}
                            onChange={this.handleChange}
                            required
                            disabled={this.state.loading}
                        />
                    </FormGroup>

                    <FormGroup>
                        <Label for="maximumConsumption">Maximum Consumption (kWh) *</Label>
                        <Input
                            type="number"
                            name="maximumConsumption"
                            id="maximumConsumption"
                            placeholder="Enter maximum consumption"
                            value={this.state.maximumConsumption}
                            onChange={this.handleChange}
                            min="0"
                            step="0.01"
                            required
                            disabled={this.state.loading}
                        />
                    </FormGroup>

                    {this.props.isAdmin && this.props.userList && (
                        <FormGroup>
                            <Label for="userId">Assign to User *</Label>
                            <Input
                                type="select"
                                name="userId"
                                id="userId"
                                value={this.state.userId}
                                onChange={this.handleChange}
                                required
                                disabled={this.state.loading}
                            >
                                <option value="">-- Select User --</option>
                                {this.props.userList.map(user => (
                                    <option key={user.id} value={user.id}>
                                        {user.name} ({user.id})
                                    </option>
                                ))}
                            </Input>
                            <small className="form-text text-muted">
                                Select which user this device belongs to
                            </small>
                        </FormGroup>
                    )}
                    
                    {!this.props.isAdmin && (
                        <div style={{ marginBottom: '15px', padding: '10px', backgroundColor: '#e7f3ff', borderRadius: '4px' }}>
                            <small style={{ color: '#004085' }}>
                                <strong>Note:</strong> Device will be assigned to your account
                            </small>
                        </div>
                    )}

                    <Row>
                        <Col sm={{size: 4, offset: 8}}>
                            <Button
                                color="primary"
                                type="submit"
                                disabled={this.state.loading}
                                block
                            >
                                {this.state.loading ? 'Creating...' : 'Create Device'}
                            </Button>
                        </Col>
                    </Row>
                </form>
            </div>
        );
    }
}

export default DeviceForm;

