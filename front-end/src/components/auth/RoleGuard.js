import React from 'react';
import { useAuth } from '../../hooks/useAuth';

export const RoleGuard = ({ 
    children, 
    requiredRole, 
    requiredRoles,
    fallback = null
}) => {
    const { hasRole } = useAuth();

    if(requiredRole && !hasRole(requiredRole)) return fallback;
    if(requiredRoles && !hasRole(requiredRoles)) return fallback;
    return children;
}