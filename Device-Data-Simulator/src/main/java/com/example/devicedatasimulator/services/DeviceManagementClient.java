package com.example.devicedatasimulator.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Client service for communicating with Device Management microservice.
 * 
 * Best Practice: Separate service class for external API calls
 * - Keeps external communication logic separate from business logic
 * - Makes testing easier (you can mock this service)
 * - Single responsibility: only handles device fetching
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DeviceManagementClient {

    private final RestTemplate restTemplate;

    @Value("${monitoring-management.endpoint}")
    private String monitoringManagementEndpoint;

    /**
     * Fetches all device IDs from the device management service.
     * Makes GET request to {endpoint}/ids
     * 
     * @return List of device UUIDs
     */
    public List<UUID> getAllDeviceIds() {
        String url = monitoringManagementEndpoint + "/ids";
        log.debug("Fetching device IDs from: {}", url);
        
        try {
            ResponseEntity<List<UUID>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<UUID>>() {}
            );

            List<UUID> deviceIds = response.getBody();
            log.debug("Successfully fetched {} device IDs", deviceIds != null ? deviceIds.size() : 0);
            return deviceIds != null ? deviceIds : Collections.emptyList();
            
        } catch (Exception e) {
            log.error("Failed to fetch device IDs from {}: {}", url, e.getMessage());
            throw e;    
        }
    }
}

