import {HOST} from '../../commons/hosts';
import RestApiClient from '../../commons/api/rest-client';

const endpoint = {
    devices: '/api/devices',
    deviceById: (id) => `/api/devices/${id}`,
    // All user-related device queries are by username, not UUID
    devicesByUser: (username) => `/api/devices/user/${username}`,
    myDevices: '/api/devices/user/me',
    maxConsumption: (id) => `/api/devices/${id}/max-consumption`,
    maxConsumptionBySerial: (serial) => `/api/devices/serial/${serial}/max-consumption`,
    myMaxConsumptionBySerial: (serial) => `/api/devices/my-device/serial/${serial}/max-consumption`
};

// Get all devices (ADMIN only)
function getAllDevices(callback) {
    let request = new Request(HOST.backend_api + endpoint.devices, {
        method: 'GET',
    });
    console.log("Get all devices URL: " + request.url);
    RestApiClient.performRequest(request, callback);
}

// Get device by ID (ADMIN only)
function getDeviceById(id, callback) {
    let request = new Request(HOST.backend_api + endpoint.deviceById(id), {
        method: 'GET',
    });
    console.log("Get device by ID URL: " + request.url);
    RestApiClient.performRequest(request, callback);
}

// Get devices by username (ADMIN only)
function getDevicesByUsername(username, callback) {
    let request = new Request(HOST.backend_api + endpoint.devicesByUser(username), {
        method: 'GET',
    });
    console.log("Get devices by username URL: " + request.url);
    RestApiClient.performRequest(request, callback);
}

// Get current user's devices (USER or ADMIN)
function getMyDevices(callback) {
    let request = new Request(HOST.backend_api + endpoint.myDevices, {
        method: 'GET',
    });
    console.log("Get my devices URL: " + request.url);
    RestApiClient.performRequest(request, callback);
}

// Create device for current user (USER only)
function createMyDevice(device, callback) {
    let request = new Request(HOST.backend_api + endpoint.devices + '/my-device', {
        method: 'POST',
        headers: {
            'Accept': 'application/json',
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(device)
    });
    console.log("Create my device URL: " + request.url);
    RestApiClient.performRequest(request, callback);
}

// Create device for any user (ADMIN only)
function createDevice(device, callback) {
    let request = new Request(HOST.backend_api + endpoint.devices, {
        method: 'POST',
        headers: {
            'Accept': 'application/json',
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(device)
    });
    console.log("Create device URL: " + request.url);
    RestApiClient.performRequest(request, callback);
}

// Delete user's own device (USER only)
function deleteMyDevice(id, callback) {
    let request = new Request(HOST.backend_api + endpoint.devices + '/my-device/' + id, {
        method: 'DELETE'
    });
    console.log("Delete my device URL: " + request.url);
    RestApiClient.performRequest(request, callback);
}

// Delete any device (ADMIN only)
function deleteDevice(id, callback) {
    let request = new Request(HOST.backend_api + endpoint.deviceById(id), {
        method: 'DELETE'
    });
    console.log("Delete device URL: " + request.url);
    RestApiClient.performRequest(request, callback);
}

// Update max consumption for user's own device identified by serial (USER only)
function updateMyDeviceMaxConsumption(serial, maxConsumption, callback) {
    let request = new Request(HOST.backend_api + endpoint.myMaxConsumptionBySerial(serial), {
        method: 'PATCH',
        headers: {
            'Accept': 'application/json',
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(maxConsumption)
    });
    console.log("Update my device max consumption URL: " + request.url);
    RestApiClient.performRequest(request, callback);
}

// Update max consumption for any device identified by serial (ADMIN only)
function updateMaxConsumption(serial, maxConsumption, callback) {
    let request = new Request(HOST.backend_api + endpoint.maxConsumptionBySerial(serial), {
        method: 'PATCH',
        headers: {
            'Accept': 'application/json',
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(maxConsumption)
    });
    console.log("Update max consumption URL: " + request.url);
    RestApiClient.performRequest(request, callback);
}

// Create user record in device management, identified by username
function createUser(username, fullName, callback) {
    const userDTO = {
        username: username,
        fullName: fullName || null
    };

    let request = new Request(HOST.backend_api + endpoint.devices + '/user', {
        method: 'POST',
        headers: {
            'Accept': 'application/json',
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(userDTO)
    });
    console.log("Create user in device management URL: " + request.url);
    RestApiClient.performRequest(request, callback);
}

export {
    getAllDevices,
    getDeviceById,
    getDevicesByUsername,
    getMyDevices,
    createMyDevice,
    createDevice,
    deleteMyDevice,
    deleteDevice,
    updateMyDeviceMaxConsumption,
    updateMaxConsumption,
    createUser
};

