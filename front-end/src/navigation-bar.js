import React from 'react'
import { Link } from 'react-router-dom';
import logo from './commons/images/icon.png';
import { tokenUtils } from './utils/tokenUtils';

import {
    DropdownItem,
    DropdownMenu,
    DropdownToggle,
    Nav,
    Navbar,
    NavbarBrand,
    UncontrolledDropdown
} from 'reactstrap';

const textStyle = {
    color: 'white',
    textDecoration: 'none'
};

const NavigationBar = () => {
    const user = tokenUtils.getUserFromToken();
    const isAuthenticated = user !== null;
    const isAdmin = user && user.role === 'ADMIN';

    const handleLogout = () => {
        tokenUtils.removeToken();
        window.location.href = '/login';
    };

    return (
        <div>
            <Navbar color="dark" light expand="md">
                <NavbarBrand href="/">
                    <img src={logo} width={"50"} height={"35"} />
                </NavbarBrand>
                <Nav className="mr-auto" navbar>

                    {isAuthenticated && (
                        <UncontrolledDropdown nav inNavbar>
                            <DropdownToggle style={textStyle} nav caret>
                                Menu
                            </DropdownToggle>
                            <DropdownMenu right >

                                <DropdownItem tag={Link} to="/devices">
                                    My Devices
                                </DropdownItem>

                                <DropdownItem tag={Link} to="/support/rule-based-ai">
                                    Rule-Based & AI Support
                                </DropdownItem>

                                <DropdownItem tag={Link} to="/support/admin">
                                    Admin Chat
                                </DropdownItem>

                                {isAdmin && (
                                    <React.Fragment>
                                        <DropdownItem tag={Link} to="/person">
                                            Manage Users
                                        </DropdownItem>
                                    </React.Fragment>
                                )}

                            </DropdownMenu>
                        </UncontrolledDropdown>
                    )}

                </Nav>

                {isAuthenticated ? (
                    <Nav className="ml-auto" navbar>
                        <span style={textStyle} className="navbar-text mr-3">
                            Welcome, <strong>{user.username}</strong> ({user.role})
                        </span>
                        <button className="btn btn-outline-light btn-sm" onClick={handleLogout}>
                            Logout
                        </button>
                    </Nav>
                ) : (
                    <Nav className="ml-auto" navbar>
                        <button className="btn btn-outline-light btn-sm" onClick={() => window.location.href = '/login'}>
                            Login
                        </button>
                    </Nav>
                )}
            </Navbar>
        </div>
    );
};

export default NavigationBar
