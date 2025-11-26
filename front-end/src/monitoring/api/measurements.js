import {HOST} from '../../commons/hosts';
import RestApiClient from '../../commons/api/rest-client';

const endpoint = {
    measurementsBySerialAndDate: (serial, date) =>
        `/api/monitoring/measurements/${serial}/range?startDate=${date}&endDate=${date}`
};

// Get measurements for a given device serial and day (date string 'YYYY-MM-DD')
function getMeasurementsForDay(serial, date, callback) {
    let request = new Request(HOST.backend_api + endpoint.measurementsBySerialAndDate(serial, date), {
        method: 'GET'
    });
    console.log("Get measurements URL: " + request.url);
    RestApiClient.performRequest(request, callback);
}

export {
    getMeasurementsForDay
};


