import {HOST} from '../../commons/hosts';
import RestApiClient from '../../commons/api/rest-client';

const MONITORING_BASE_URL = '/api/monitoring/measurements';

export const getMeasurementsBySerial = (serial, startDate, endDate, callback) => {
    let url = `${MONITORING_BASE_URL}/${serial}/range`;
    const params = [];
    
    if (startDate) {
        params.push(`startDate=${startDate}`);
    }
    if (endDate) {
        params.push(`endDate=${endDate}`);
    }
    
    if (params.length > 0) {
        url += '?' + params.join('&');
    }
    
    let request = new Request(HOST.backend_api + url, {
        method: 'GET',
    });
    console.log("Get measurements URL: " + request.url);
    RestApiClient.performRequest(request, callback);
};

