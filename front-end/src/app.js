import React from 'react'
import {BrowserRouter as Router, Route, Switch} from 'react-router-dom'
import NavigationBar from './navigation-bar'
import Home from './home/home';
import UserContainer from './user/user-container'
import DeviceContainer from './device/device-container'
import Login from './components/auth/Login'
import Register from './components/auth/Register'
import Unauthorized from './components/auth/Unauthorized'
import ProtectedRoute from './components/auth/ProtectedRoute'
import SupportMainPage from './components/support/SupportMainPage'
import DeviceNotificationService from './components/notifications/DeviceNotificationService'

import ErrorPage from './commons/errorhandling/error-page';
import styles from './commons/styles/project-style.css';

class App extends React.Component {


    render() {

        return (
            <div className={styles.back}>
            <Router>
                <div>
                    <DeviceNotificationService />
                    <NavigationBar />
                    <Switch>

                        <Route
                            exact
                            path='/'
                            render={() => <Home/>}
                        />

                        <Route
                            exact
                            path='/login'
                            render={() => <Login/>}
                        />

                        <Route
                            exact
                            path='/register'
                            render={() => <Register/>}
                        />

                        <Route
                            exact
                            path='/unauthorized'
                            render={() => <Unauthorized/>}
                        />

                        {/* Protected route - Users management (ADMIN only) */}
                        <Route
                            exact
                            path='/person'
                            render={() => (
                                <ProtectedRoute requiredRole="ADMIN">
                                    <UserContainer/>
                                </ProtectedRoute>
                            )}
                        />

                        {/* Protected route - Device management (USER and ADMIN) */}
                        <Route
                            exact
                            path='/devices'
                            render={() => (
                                <ProtectedRoute requiredRoles={["USER", "ADMIN"]}>
                                    <DeviceContainer/>
                                </ProtectedRoute>
                            )}
                        />

                        {/* Protected route - Rule-Based & AI Support (USER and ADMIN) */}
                        <Route
                            exact
                            path='/support/rule-based-ai'
                            render={() => (
                                <ProtectedRoute requiredRoles={["USER", "ADMIN"]}>
                                    <SupportMainPage chatType="rule-based-ai"/>
                                </ProtectedRoute>
                            )}
                        />

                        {/* Protected route - Admin Chat (USER and ADMIN) */}
                        <Route
                            exact
                            path='/support/admin'
                            render={() => (
                                <ProtectedRoute requiredRoles={["USER", "ADMIN"]}>
                                    <SupportMainPage chatType="admin"/>
                                </ProtectedRoute>
                            )}
                        />

                        {/*Error*/}
                        <Route
                            exact
                            path='/error'
                            render={() => <ErrorPage/>}
                        />

                        <Route render={() =><ErrorPage/>} />
                    </Switch>
                </div>
            </Router>
            </div>
        )
    };
}

export default App
