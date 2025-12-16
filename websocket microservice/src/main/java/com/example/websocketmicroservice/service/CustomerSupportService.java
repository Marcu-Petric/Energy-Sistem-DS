package com.example.websocketmicroservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;

/**
 * Service to communicate with Customer Support microservice
 * 
 * BEST PRACTICE: Separate service-to-service communication into its own service class
 * This keeps concerns separated and makes testing easier
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerSupportService {

    private final WebClient.Builder webClientBuilder;

    @Value("${customer.support.url}")
    private String customerSupportUrl;

    @Value("${customer.support.api.key}")
    private String apiKey;

    /**
     * Send support message to Customer Support microservice and get response
     * 
     * @param message User's message
     * @param username Username of the user
     * @return Response from Customer Support service
     */
    public Map<String, String> getSupportResponse(String message, String username) {
        try {
            log.debug("Sending support request to Customer Support service: message='{}', username='{}'", 
                    message, username);

            // Create request matching Customer Support service format
            Map<String, String> request = new HashMap<>();
            request.put("message", message);
            request.put("username", username);

            // BEST PRACTICE: Use WebClient for async HTTP calls
            // This doesn't block the WebSocket thread, keeping it responsive
            Map<String, Object> response = webClientBuilder.build()
                    .post()
                    .uri(customerSupportUrl + "/api/support/process")
                    .header("X-API-Key", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block(); // Block for now, but could be made async

            if (response != null) {
                Map<String, String> result = new HashMap<>();
                result.put("response", (String) response.get("response"));
                result.put("responseType", (String) response.get("responseType"));
                
                log.debug("Received response from Customer Support: type={}", 
                        response.get("responseType"));
                return result;
            }

            log.warn("Empty response from Customer Support service");
            return createErrorResponse("No response from support service");

        } catch (Exception e) {
            log.error("Error calling Customer Support service: {}", e.getMessage(), e);
            return createErrorResponse("Support service temporarily unavailable");
        }
    }

    private Map<String, String> createErrorResponse(String message) {
        Map<String, String> error = new HashMap<>();
        error.put("response", message);
        error.put("responseType", "ERROR");
        return error;
    }
}

