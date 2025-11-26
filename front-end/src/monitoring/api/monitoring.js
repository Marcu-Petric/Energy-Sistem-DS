import {HOST} from '../../commons/hosts';
import RestApiClient from '../../commons/api/rest-client';

const endpoint = {
    device: '/api/monitoring/device'
};

// Create device in monitoring service (by serial)
function createDevice(serial, callback) {
    const payload = { serial: serial };

    let request = new Request(HOST.backend_api + endpoint.device, {
        method: 'POST',
        headers: {
            'Accept': 'application/json',
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(payload)
    });

    console.log("Create monitoring device URL: " + request.url);
    RestApiClient.performRequest(request, callback);
}

export {
    createDevice
};


