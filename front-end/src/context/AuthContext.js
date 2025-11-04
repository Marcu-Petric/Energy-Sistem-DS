import React, { createContext, useState, useEffect } from 'react';
import { tokenUtils } from '../utils/tokenUtils';

export const AuthContext = createContext();

export const AuthProvider = ({ children }) => {

    const [user, setUser] = useState(null);
    const [loading, setIsLoading] = useState(true);

    useEffect(() => {
        const initAuth = () => {
            const userData = tokenUtils.getUserFromToken();
            setUser(userData);
            setIsLoading(false);
        };
        initAuth();
    }, []);

    const login = (token) => {
        tokenUtils.setToken(token);
        const userData = tokenUtils.getUserFromToken();
        setUser(userData);
    };

    const logout = () => {
        tokenUtils.removeToken();
        setUser(null);
    };

    const isAuthenticated = () => {
        return user !== null && tokenUtils.getValidToken() !== null;
    };

    const hasRole = (roles) => {
        if (!user) return false;
        if (!Array.isArray(roles)) roles = [roles];
        return roles.some(role => user.role === role);
    };

    const isAdmin = () => {
        return hasRole('ADMIN');
    };

    const isUser = () => {
        return hasRole('USER');
    };

    const getToken = () => {
        return tokenUtils.getValidToken();
    };
    
    const value = {
        user,              // { id, username, role, exp } or null
        loading,           // true while initializing
        login,             // (token) => void
        logout,            // () => void
        isAuthenticated,   // () => boolean
        hasRole,           // (role) => boolean
        isAdmin,           // () => boolean
        isUser,            // () => boolean
        getToken           // () => string | null
    };

    return (
    <AuthContext.Provider value={value}>
        {children}
    </AuthContext.Provider>
    );

}