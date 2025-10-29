import { tokenUtils } from '../../utils/tokenUtils';

function performRequest(request, callback){

    const token = tokenUtils.getToken();

    // Clone the request with the Authorization header
    let requestWithAuth = request;
    if(token){
        // Create new Headers object from the original request
        const headers = new Headers(request.headers);
        headers.append('Authorization', `Bearer ${token}`);
        
        // Clone the request with new headers
        requestWithAuth = new Request(request, {
            headers: headers
        });
        
        console.log(' Added Authorization header with token');
    } else {
        console.log(' No token available, request will be sent without auth');
    }

    fetch(requestWithAuth)
        .then(
            function(response) {
                console.log(' Response status:', response.status);
                
                if(response.status === 401){
                    console.log(' 401 Unauthorized - Token was rejected by backend');
                    tokenUtils.removeToken();
                    window.location.href = '/login';
                    callback(null, response.status, { message: 'Session expired. Please login again.' });
                    return;
                }

                if(response.status === 403) {
                    response.json()
                        .then(err => callback(null, response.status,  err))
                        .catch(() => callback(null, response.status, { message: 'Access denied.' }));
                    return;
                }

                if (response.ok) {
                    response.json()
                    .then(json => callback(json, response.status,null))
                    .catch(() => callback(null, response.status,  { message: 'Invalid response format' }));
                }
                else {
                    response.json()
                    .then(err => callback(null, response.status,  err))
                    .catch(() => callback(null, response.status,  {  message: 'Request failed' }));
                }
            })
        .catch(function (err) {
            //catch any other unexpected error, and set custom code for error = 1
            callback(null, 1, err)
        });
}

export default {
    performRequest
};
