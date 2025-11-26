import {HOST} from '../../commons/hosts';
import RestApiClient from "../../commons/api/rest-client";


const endpoint = {
    user: '/api/users'
};

function getUsers(callback) {
    let request = new Request(HOST.backend_api + endpoint.user, {
        method: 'GET',
    });
    console.log(request.url);
    RestApiClient.performRequest(request, callback);
}

function getUserById(params, callback){
    let request = new Request(HOST.backend_api + endpoint.user + params.id, {
       method: 'GET'
    });

    console.log(request.url);
    RestApiClient.performRequest(request, callback);
}

function postUser(user, callback){
    let request = new Request(HOST.backend_api + endpoint.user , {
        method: 'POST',
        headers : {
            'Accept': 'application/json',
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(user)
    });

    console.log("URL: " + request.url);

    RestApiClient.performRequest(request, callback);
}

function deleteMe(callback) {
    let request = new Request(HOST.backend_api + endpoint.user + '/me', {
        method: 'DELETE'
    });
    console.log("Delete my account URL: " + request.url);
    RestApiClient.performRequest(request, callback);
}

function deleteUserByUsername(username, callback){
    let request = new Request(HOST.backend_api + endpoint.user + '/by-username/' + username, {
        method: 'DELETE'
    });

    console.log("Delete user by username URL: " + request.url);
    RestApiClient.performRequest(request, callback);
}

// Update user name by username (ADMIN only)
function updateUserName(username, nameData, callback) {
    let request = new Request(HOST.backend_api + endpoint.user + '/by-username/' + username + '/name', {
        method: 'PATCH',
        headers: {
            'Accept': 'application/json',
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(nameData)
    });

    console.log("Update user name URL: " + request.url);
    RestApiClient.performRequest(request, callback);
}

export {
    getUsers,
    getUserById,
    postUser,
    deleteMe,
    deleteUserByUsername,
    updateUserName
};
