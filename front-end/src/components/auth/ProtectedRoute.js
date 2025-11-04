import React from 'react';
import { Redirect } from 'react-router-dom';
import { tokenUtils } from '../../utils/tokenUtils';

/**
 * Protected Route Component for React Router v5
 * Wraps content and checks authentication/authorization
 */
class ProtectedRoute extends React.Component {
    render() {
        const { children, requiredRole, requiredRoles } = this.props;
        
        const user = tokenUtils.getUserFromToken();

        if (!user) {
            return <Redirect to="/login" />;
        }

        if (requiredRole && user.role !== requiredRole) {
            return <Redirect to="/unauthorized" />;
        }

        if (requiredRoles && !requiredRoles.includes(user.role)) {
            return <Redirect to="/unauthorized" />;
        }

        return children;
    }
}

export default ProtectedRoute;
