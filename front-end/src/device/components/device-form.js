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
import * as API_MONITORING from '../../monitoring/api/monitoring';
import { tokenUtils } from '../../utils/tokenUtils';
import APIResponseErrorMessage from "../../commons/errorhandling/api-response-error-message";

class DeviceForm extends React.Component {

    constructor(props) {
        super(props);
        this.handleSubmit = this.handleSubmit.bind(this);
        this.handleChange = this.handleChange.bind(this);

        // Get current user's data from token
        const currentUser = tokenUtils.getUserFromToken();
        const currentUsername = currentUser ? currentUser.username : '';

        const generateSerial = () => {
            return 'DEV-' + Math.random().toString(36).substring(2, 8).toUpperCase();
        };

        this.state = {
            serial: generateSerial(),
            name: '',
            maximumConsumption: '',
            // For admin: selected username; for regular user this is not used by backend
            username: currentUsername,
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

        const serial = this.state.serial;
        const maxConsumptionValue = parseFloat(this.state.maximumConsumption);

        // 1) Always create device in monitoring service first (by serial)
        API_MONITORING.createDevice(serial, (monitorResult, monitorStatus, monitorErr) => {
            if (!(monitorResult !== null && (monitorStatus === 200 || monitorStatus === 201))) {
                this.setState({
                    errorStatus: monitorStatus,
                    error: monitorErr || { message: 'Failed to create device in monitoring service' },
                    loading: false
                });
                return; // do not call device-management if monitoring failed
            }

            // 2) Wait a bit to let monitoring commit, then create device in device-management
            setTimeout(() => {
                if (this.props.isAdmin) {
                    const deviceData = {
                        username: this.state.username,
                        serial: serial,
                        name: this.state.name,
                        maximumConsumption: maxConsumptionValue
                    };

                    API_DEVICES.createDevice(deviceData, (result, status, err) => {
                        this.handleCreateResponse(result, status, err, currentUser);
                    });
                } else {
                    const deviceData = {
                        serial: serial,
                        name: this.state.name,
                        maximumConsumption: maxConsumptionValue
                    };

                    API_DEVICES.createMyDevice(deviceData, (result, status, err) => {
                        this.handleCreateResponse(result, status, err, currentUser);
                    });
                }
            }, 2000); // 2 second delay before calling device-management
        });
    }

    handleCreateResponse(result, status, err, currentUser) {
        if (result !== null && (status === 200 || status === 201)) {
            this.setState({
                serial: '',
                name: '',
                maximumConsumption: '',
                username: currentUser ? currentUser.username : '',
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
                        <Label for="serial">Device Serial *</Label>
                        <Input
                            type="text"
                            name="serial"
                            id="serial"
                            placeholder="Enter device serial"
                            value={this.state.serial}
                            onChange={this.handleChange}
                            required
                            disabled={this.state.loading}
                        />
                    </FormGroup>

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
                            <Label for="username">Assign to User *</Label>
                            <Input
                                type="select"
                                name="username"
                                id="username"
                                value={this.state.username}
                                onChange={this.handleChange}
                                required
                                disabled={this.state.loading}
                            >
                                <option value="">-- Select User --</option>
                                {this.props.userList.map(user => (
                                    <option key={user.username} value={user.username}>
                                        {user.name} ({user.username})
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

