import jwt_decode from 'jwt-decode';

const TOKEN_KEY = 'jwt_token';

export const tokenUtils = {

    setToken(token) {
        localStorage.setItem(TOKEN_KEY, token);
    },
    
    getToken() {
        return localStorage.getItem(TOKEN_KEY);
    },

    removeToken() {
        localStorage.removeItem(TOKEN_KEY);
    },

    decodeToken(token) {
        try {
            return jwt_decode(token);
        } catch (error) {
            console.error('Failed to decode token:', error);
            return null;
        }
    },

    isTokenExpired(decodedToken) {
        if (!decodedToken || !decodedToken.exp) return true;
        const now = Math.floor(Date.now() / 1000); // Convert to seconds
        return decodedToken.exp < now;
    },

    getUserFromToken() {
        const token = this.getToken();
        if (!token) return null;

        const decoded = this.decodeToken(token);
        if (!decoded) {
            this.removeToken();
            return null;
        }

        if (this.isTokenExpired(decoded)) {
            this.removeToken();
            return null;
        }

        return {
            id: decoded.sub,
            username: decoded.username,
            role: decoded.role,
            exp: decoded.exp    
        };
    }

}