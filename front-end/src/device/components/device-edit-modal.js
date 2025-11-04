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
import * as API_DEVICES from '../api/device';
import APIResponseErrorMessage from "../../commons/errorhandling/api-response-error-message";

class DeviceEditModal extends React.Component {

    constructor(props) {
        super(props);
        this.handleUpdate = this.handleUpdate.bind(this);
        this.handleDelete = this.handleDelete.bind(this);
        this.handleChange = this.handleChange.bind(this);

        this.state = {
            maximumConsumption: props.device ? props.device.maximumConsumption : '',
            errorStatus: 0,
            error: null,
            loading: false
        };
    }

    componentDidUpdate(prevProps) {
        // Update state if device prop changes
        if (this.props.device && this.props.device !== prevProps.device) {
            this.setState({
                maximumConsumption: this.props.device.maximumConsumption,
                errorStatus: 0,
                error: null
            });
        }
    }

    handleChange(event) {
        this.setState({ maximumConsumption: event.target.value });
    }

    handleUpdate() {
        this.setState({ loading: true, errorStatus: 0, error: null });

        const maxConsumptionDTO = {
            maximumConsumption: parseFloat(this.state.maximumConsumption)
        };

        const deviceId = this.props.device.id;

        // Use correct endpoint based on role
        const updateFunction = this.props.isAdmin 
            ? API_DEVICES.updateMaxConsumption 
            : API_DEVICES.updateMyDeviceMaxConsumption;

        updateFunction(deviceId, maxConsumptionDTO, (result, status, err) => {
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
        if (!window.confirm(`Are you sure you want to delete device "${this.props.device.name}"?`)) {
            return;
        }

        this.setState({ loading: true, errorStatus: 0, error: null });

        const deviceId = this.props.device.id;

        // Use correct endpoint based on role
        const deleteFunction = this.props.isAdmin 
            ? API_DEVICES.deleteDevice 
            : API_DEVICES.deleteMyDevice;

        deleteFunction(deviceId, (result, status, err) => {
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
        const { device, isOpen, toggle } = this.props;

        if (!device) return null;

        return (
            <Modal isOpen={isOpen} toggle={toggle} size="md">
                <ModalHeader toggle={toggle}>
                    Edit / Delete Device: {device.name}
                </ModalHeader>
                <ModalBody>
                    {this.state.errorStatus > 0 && 
                        <APIResponseErrorMessage 
                            errorStatus={this.state.errorStatus} 
                            error={this.state.error}
                        />
                    }

                    <FormGroup>
                        <Label for="deviceName">Device Name</Label>
                        <Input
                            type="text"
                            id="deviceName"
                            value={device.name}
                            disabled
                            readOnly
                        />
                        <small className="form-text text-muted">
                            (Name cannot be changed)
                        </small>
                    </FormGroup>

                    <FormGroup>
                        <Label for="maximumConsumption">Maximum Consumption (kWh) *</Label>
                        <Input
                            type="number"
                            id="maximumConsumption"
                            value={this.state.maximumConsumption}
                            onChange={this.handleChange}
                            min="0"
                            step="0.01"
                            required
                            disabled={this.state.loading}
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
                                {this.state.loading ? 'Deleting...' : 'Delete Device'}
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
                                {this.state.loading ? 'Updating...' : 'Update'}
                            </Button>
                        </Col>
                    </Row>
                </ModalFooter>
            </Modal>
        );
    }
}

export default DeviceEditModal;

