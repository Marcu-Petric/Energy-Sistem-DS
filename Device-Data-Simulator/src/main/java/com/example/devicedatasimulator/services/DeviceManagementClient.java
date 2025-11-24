package com.example.devicedatasimulator.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeviceManagementClient {

    private final RestTemplate restTemplate;

    @Value("${monitoring-management.endpoint}")
    private String monitoringManagementEndpoint;


    public List<String> getAllDeviceSerials() {
        String url = monitoringManagementEndpoint + "/monitoring/device";
        log.debug("Fetching device serials from: {}", url);
        
        try {
            ResponseEntity<List<String>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<String>>() {}
            );

            List<String> deviceSerials = response.getBody();
            log.debug("Successfully fetched {} device serials", deviceSerials != null ? deviceSerials.size() : 0);
            return deviceSerials != null ? deviceSerials : Collections.emptyList();
            
        } catch (Exception e) {
            log.error("Failed to fetch device IDs from {}: {}", url, e.getMessage());
            throw e;    
        }
    }
}

