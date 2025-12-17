import React from 'react';
import {
    Button,
    Card,
    CardHeader,
    Col,
    Modal,
    ModalBody,
    ModalHeader,
    Row,
    FormGroup,
    Label,
    Input
} from 'reactstrap';
import DeviceTable from './components/device-table';
import DeviceForm from './components/device-form';
import DeviceEditModal from './components/device-edit-modal';
import DeviceHistoryModal from './components/device-history-modal';
import { tokenUtils } from '../utils/tokenUtils';
import * as API_DEVICES from './api/device';
import * as API_USERS from '../user/api/user';
import APIResponseErrorMessage from "../commons/errorhandling/api-response-error-message";

class DeviceContainer extends React.Component {

    constructor(props) {
        super(props);
        this.toggleForm = this.toggleForm.bind(this);
        this.toggleEditModal = this.toggleEditModal.bind(this);
        this.handleDeviceClick = this.handleDeviceClick.bind(this);
        this.reload = this.reload.bind(this);
        this.handleUserFilterChange = this.handleUserFilterChange.bind(this);
        this.loadAllDevices = this.loadAllDevices.bind(this);
        this.loadMyDevices = this.loadMyDevices.bind(this);
        this.loadDevicesByUser = this.loadDevicesByUser.bind(this);

        const currentUser = tokenUtils.getUserFromToken();
        const isAdmin = currentUser && currentUser.role === 'ADMIN';

        this.state = {
            isAdmin: isAdmin,
            currentUser: currentUser,
            selected: false,
            editModalOpen: false,
            historyModalOpen: false,
            selectedDevice: null,
            tableData: [],
            isLoaded: false,
            errorStatus: 0,
            error: null,
            // Admin-specific state
            userList: [],
            selectedUserId: 'all', // 'all', 'me', or specific user ID
        };
    }

    componentDidMount() {
        this.fetchDevices();
        if (this.state.isAdmin) {
            this.fetchUsers();
        }
    }

    fetchUsers() {
        API_USERS.getUsers((result, status, err) => {
            if (result !== null && status === 200) {
                this.setState({
                    userList: result
                });
            }
        });
    }

    fetchDevices() {
        const { isAdmin, selectedUserId } = this.state;

        if (isAdmin) {
            if (selectedUserId === 'all') {
                this.loadAllDevices();
            } else if (selectedUserId === 'me') {
                this.loadMyDevices();
            } else {
                this.loadDevicesByUser(selectedUserId);
            }
        } else {
            // USER: always load own devices
            this.loadMyDevices();
        }
    }

    loadAllDevices() {
        API_DEVICES.getAllDevices((result, status, err) => {
            if (result !== null && status === 200) {
                this.setState({
                    tableData: result,
                    isLoaded: true,
                    errorStatus: 0,
                    error: null
                });
            } else {
                this.setState({
                    errorStatus: status,
                    error: err,
                    isLoaded: true
                });
            }
        });
    }

    loadMyDevices() {
        API_DEVICES.getMyDevices((result, status, err) => {
            if (result !== null && status === 200) {
                this.setState({
                    tableData: result,
                    isLoaded: true,
                    errorStatus: 0,
                    error: null
                });
            } else {
                this.setState({
                    errorStatus: status,
                    error: err,
                    isLoaded: true
                });
            }
        });
    }

    loadDevicesByUser(userId) {
        API_DEVICES.getDevicesByUserId(userId, (result, status, err) => {
            if (result !== null && status === 200) {
                this.setState({
                    tableData: result,
                    isLoaded: true,
                    errorStatus: 0,
                    error: null
                });
            } else {
                this.setState({
                    errorStatus: status,
                    error: err,
                    isLoaded: true
                });
            }
        });
    }

    handleUserFilterChange(event) {
        const selectedUserId = event.target.value;
        this.setState({
            selectedUserId: selectedUserId,
            isLoaded: false
        }, () => {
            this.fetchDevices();
        });
    }

    toggleForm() {
        this.setState({selected: !this.state.selected});
    }

    toggleEditModal() {
        this.setState({
            editModalOpen: !this.state.editModalOpen,
            selectedDevice: null
        });
    }

    toggleHistoryModal() {
        this.setState({
            historyModalOpen: !this.state.historyModalOpen,
            selectedDevice: null
        });
    }

    handleDeviceClick(device, action = 'edit') {
        if (action === 'history') {
            this.setState({
                selectedDevice: device,
                historyModalOpen: true
            });
        } else {
            this.setState({
                selectedDevice: device,
                editModalOpen: true
            });
        }
    }

    reload() {
        this.setState({
            isLoaded: false
        });
        this.toggleForm();
        this.fetchDevices();
    }

    render() {
        const { isAdmin, userList, selectedUserId, currentUser } = this.state;

        return (
            <div>
                <CardHeader>
                    <Row>
                        <Col sm={6}>
                            <strong>Device Management</strong>
                        </Col>
                        <Col sm={6} style={{textAlign: 'right'}}>
                            <Button color="primary" onClick={this.toggleForm}>
                                Add Device
                            </Button>
                        </Col>
                    </Row>
                </CardHeader>
                <Card>
                    <br/>

                    {/* Admin Filter */}
                    {isAdmin && (
                        <Row>
                            <Col sm={{size: '8', offset: 1}}>
                                <FormGroup>
                                    <Label for="userFilter"><strong>Filter by User:</strong></Label>
                                    <Input
                                        type="select"
                                        name="userFilter"
                                        id="userFilter"
                                        value={selectedUserId}
                                        onChange={this.handleUserFilterChange}
                                    >
                                        <option value="all">All Devices</option>
                                        <option value="me">My Devices</option>
                                        <optgroup label="Users">
                                            {userList.map(user => (
                                                <option key={user.id} value={user.id}>
                                                    {user.name} ({user.id})
                                                </option>
                                            ))}
                                        </optgroup>
                                    </Input>
                                </FormGroup>
                                <hr />
                            </Col>
                        </Row>
                    )}

                    <Row>
                        <Col sm={{size: '8', offset: 1}}>
                            {!isAdmin && (
                                <div style={{ marginBottom: '15px', padding: '10px', backgroundColor: '#e7f3ff', borderRadius: '4px' }}>
                                    <small style={{ color: '#004085' }}>
                                        <strong>Your Devices:</strong> Viewing devices assigned to {currentUser.username}
                                    </small>
                                </div>
                            )}

                            {this.state.isLoaded && (
                                <DeviceTable 
                                    tableData={this.state.tableData}
                                    showUserColumn={isAdmin && selectedUserId === 'all'}
                                    onDeviceClick={this.handleDeviceClick}
                                />
                            )}
                            
                            {this.state.errorStatus > 0 && (
                                <APIResponseErrorMessage
                                    errorStatus={this.state.errorStatus}
                                    error={this.state.error}
                                />
                            )}
                        </Col>
                    </Row>
                </Card>

                <Modal isOpen={this.state.selected} toggle={this.toggleForm}
                       className={this.props.className} size="lg">
                    <ModalHeader toggle={this.toggleForm}>Add Device</ModalHeader>
                    <ModalBody>
                        <DeviceForm 
                            reloadHandler={this.reload}
                            isAdmin={isAdmin}
                            userList={this.state.userList}
                        />
                    </ModalBody>
                </Modal>

                <DeviceEditModal 
                    isOpen={this.state.editModalOpen}
                    toggle={this.toggleEditModal}
                    device={this.state.selectedDevice}
                    isAdmin={isAdmin}
                    onUpdate={this.fetchDevices.bind(this)}
                    onDelete={this.fetchDevices.bind(this)}
                />

                <DeviceHistoryModal 
                    isOpen={this.state.historyModalOpen}
                    toggle={this.toggleHistoryModal.bind(this)}
                    device={this.state.selectedDevice}
                />
            </div>
        );
    }
}

export default DeviceContainer;

