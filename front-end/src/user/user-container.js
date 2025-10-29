import React from 'react';
import APIResponseErrorMessage from "../commons/errorhandling/api-response-error-message";
import {
    Card,
    CardHeader,
    Col,
    Row
} from 'reactstrap';
import AdminUserForm from "./components/admin-user-form";
import UserEditModal from "./components/user-edit-modal";
import { tokenUtils } from "../utils/tokenUtils";

import * as API_USERS from "./api/user"
import UserTable from "./components/user-table";



class UserContainer extends React.Component {

    constructor(props) {
        super(props);
        this.toggleForm = this.toggleForm.bind(this);
        this.toggleEditModal = this.toggleEditModal.bind(this);
        this.handleUserClick = this.handleUserClick.bind(this);
        this.reload = this.reload.bind(this);
        this.state = {
            selected: false,
            editModalOpen: false,
            selectedUser: null,
            collapseForm: false,
            tableData: [],
            isLoaded: false,
            errorStatus: 0,
            error: null
        };
    }

    componentDidMount() {
        this.fetchPersons();
    }

    fetchPersons() {
        return API_USERS.getUsers((result, status, err) => {
            if (result !== null && status === 200) {
                this.setState({
                    tableData: result,
                    isLoaded: true
                });
            } else {
                this.setState(({
                    errorStatus: status,
                    error: err
                }));
            }
        });
    }

    toggleForm() {
        this.setState({selected: !this.state.selected});
    }

    toggleEditModal() {
        this.setState({
            editModalOpen: !this.state.editModalOpen,
            selectedUser: null
        });
    }

    handleUserClick(user) {
        this.setState({
            selectedUser: user,
            editModalOpen: true
        });
    }

    reload() {
        this.setState({
            isLoaded: false
        });
        this.toggleForm();
        this.fetchPersons();
    }

    render() {
        const currentUser = tokenUtils.getUserFromToken();
        const isAdmin = currentUser && currentUser.role === 'ADMIN';

        return (
            <div>
                <CardHeader>
                    <Row>
                        <Col sm={6}>
                            <strong> User Management </strong>
                        </Col>
                        <Col sm={6} style={{textAlign: 'right'}}>
                            {isAdmin && <AdminUserForm reloadHandler={this.reload} />}
                        </Col>
                    </Row>
                </CardHeader>
                <Card>
                    <br/>
                    <Row>
                        <Col sm={{size: '8', offset: 1}}>
                            {!this.state.isLoaded && this.state.errorStatus === 0 && (
                                <div style={{textAlign: 'center', padding: '20px'}}>
                                    <p>Loading users...</p>
                                </div>
                            )}
                            
                            {this.state.isLoaded && this.state.tableData.length === 0 && (
                                <div style={{textAlign: 'center', padding: '20px'}}>
                                    <p>No users found.</p>
                                </div>
                            )}
                            
                            {this.state.isLoaded && this.state.tableData.length > 0 && (
                                <UserTable 
                                    tableData={this.state.tableData}
                                    isAdmin={isAdmin}
                                    onUserClick={this.handleUserClick}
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

                <UserEditModal 
                    isOpen={this.state.editModalOpen}
                    toggle={this.toggleEditModal}
                    user={this.state.selectedUser}
                    onUpdate={this.fetchPersons.bind(this)}
                    onDelete={this.fetchPersons.bind(this)}
                />
            </div>
        )

    }
}


export default UserContainer;
