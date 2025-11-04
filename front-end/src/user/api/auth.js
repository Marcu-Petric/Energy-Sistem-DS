import {HOST} from '../../commons/hosts';
import RestApiClient from "../../commons/api/rest-client";

const endpoint = {
    login: '/api/auth/login',
    register: '/api/auth/register',
    auth: '/api/auth'
};

function login(credentials, callback) {
    let request = new Request(HOST.backend_api + endpoint.login, {
        method: 'POST',
        headers: {
            'Accept': 'application/json',
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(credentials)
    });

    console.log("Login URL: " + request.url);
    
    // Login doesn't need token, so we use fetch directly
    // to avoid the 401 redirect loop
    fetch(request)
        .then(function(response) {
            if (response.ok) {
                response.json().then(json => callback(json, response.status, null));
            } else {
                response.json()
                    .then(err => callback(null, response.status, err))
                    .catch(() => callback(null, response.status, { message: 'Invalid credentials' }));
            }
        })
        .catch(function(err) {
            callback(null, 1, err);
        });
}

function register(userData, callback) {
    let request = new Request(HOST.backend_api + endpoint.register, {
        method: 'POST',
        headers: {
            'Accept': 'application/json',
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(userData)
    });

    console.log("Register URL: " + request.url);
    
    fetch(request)
        .then(function(response) {
            if (response.ok) {
                response.json().then(json => callback(json, response.status, null));
            } else {
                response.json()
                    .then(err => callback(null, response.status, err))
                    .catch(() => callback(null, response.status, { message: 'Registration failed' }));
            }
        })
        .catch(function(err) {
            callback(null, 1, err);
        });
}

function rollbackRegistration(token, callback) {
    let request = new Request(HOST.backend_api + endpoint.auth + '/rollback', {
        method: 'POST',
        headers: {
            'Accept': 'application/json',
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({ token: token })
    });
    console.log("Rollback registration URL: " + request.url);
    
    fetch(request)
        .then(function(response) {
            if (response.status === 204 || response.ok) {
                callback({}, response.status, null);
            } else {
                response.json()
                    .then(err => callback(null, response.status, err))
                    .catch(() => callback(null, response.status, { message: 'Rollback failed' }));
            }
        })
        .catch(function(err) {
            callback(null, 1, err);
        });
}

export {
    login,
    register,
    rollbackRegistration
};

