package com.example.devicedatasimulator.services;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

@Component
@RequiredArgsConstructor
@Slf4j
@Getter
public class DeviceIdCache {

    private final DeviceManagementClient deviceManagementClient;

    private final CopyOnWriteArrayList<String> deviceSerials = new CopyOnWriteArrayList<>();
    
    private volatile boolean initialized = false;

    @PostConstruct
    public void initialize() {
        log.info("Initializing device serial cache...");
        refreshCache();
        
        if (deviceSerials.isEmpty() && !initialized) {
            log.warn("Device serial cache initialized empty - monitoring service may be unavailable");
        } else {
            log.info("Device serial cache initialized with {} device serials", deviceSerials.size());
        }
    }

    /**
     * Periodically refreshes the cache.
     * Runs every 10 seconds (for testing - change to 180000 for production).
     * <p>
     * Best Practice:
     * - Periodic refresh keeps cache up-to-date
     * - Resilient error handling: keeps last known good state on failure
     * - Fixed delay ensures refresh happens after previous completes
     */
    @Scheduled(fixedDelay = 30000) // 10 seconds for testing (use 180000 for production = 3 minutes)
    public void refreshCache() {
        log.debug("Refreshing device serial cache...");
        
        try {
            List<String> newDeviceSerials = deviceManagementClient.getAllDeviceSerials();
            
            if (newDeviceSerials != null && !newDeviceSerials.isEmpty()) {
                deviceSerials.clear();
                deviceSerials.addAll(newDeviceSerials);
                initialized = true;
                
                log.info("Device serial cache refreshed successfully: {} devices", deviceSerials.size());
            } else if (initialized) {
                log.warn("Monitoring service returned empty list, keeping existing cache ({} devices)", 
                        deviceSerials.size());
            } else {
                log.debug("Monitoring service returned empty list (service may not be ready yet)");
            }
        } catch (Exception e) {
            log.error("Failed to refresh device serial cache: {}. Keeping existing cache ({} devices)", 
                    e.getMessage(), deviceSerials.size());
            // Don't clear cache on error - keep last known good state (resilient design)
        }
    }

}

