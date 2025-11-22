package com.example.devicedatasimulator.services;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

@Component
@RequiredArgsConstructor
@Slf4j
@Getter
@Setter
public class DeviceIdCache {

    private final DeviceManagementClient deviceManagementClient;

    private final CopyOnWriteArrayList<UUID> deviceIds = new CopyOnWriteArrayList<>();
    
    private volatile boolean initialized = false;

    @PostConstruct
    public void initialize() {
        log.info("Initializing device ID cache...");
        refreshCache();
        
        if (deviceIds.isEmpty() && !initialized) {
            log.warn("Device ID cache initialized empty - device management service may be unavailable");
        } else {
            log.info("Device ID cache initialized with {} device IDs", deviceIds.size());
        }
    }

    /**
     * Periodically refreshes the cache.
     * Runs every 3 minutes.
     * <p>
     * Best Practice:
     * - Periodic refresh keeps cache up-to-date
     * - Exceptions propagate to global exception handler
     * - Fixed delay ensures refresh happens after previous completes
     */
    @Scheduled(fixedDelay = 180000) // 3 minutes
    public void refreshCache() {
        log.debug("Refreshing device ID cache...");
        List<UUID> newDeviceIds = deviceManagementClient.getAllDeviceIds();
        
        if (newDeviceIds != null && !newDeviceIds.isEmpty()) {
            deviceIds.clear();
            deviceIds.addAll(newDeviceIds);
            initialized = true;
            
            log.info("Device ID cache refreshed successfully: {} devices", deviceIds.size());
        } else if (initialized) {
            log.warn("Device management service returned empty list, keeping existing cache ({} devices)", 
                    deviceIds.size());
        } else {
            log.debug("Device management service returned empty list (service may not be ready yet)");
        }
    }

    public void forEachDeviceId(Consumer<UUID> consumer) {
        deviceIds.forEach(consumer);
    }

    public int getCacheSize() {
        return deviceIds.size();
    }
}

