package com.example.devicedatasimulator.services;

import com.example.devicedatasimulator.config.RabbitConfig;
import com.example.devicedatasimulator.entities.SensorData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Service for producing sensor readings.
 * 
 * Best Practice: Uses DeviceIdCache instead of direct list injection
 * - Cache is managed separately (separation of concerns)
 * - Cache handles refresh logic
 * - Producer just reads from cache (simple and fast)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SensorReadingProducer {
    private final RabbitTemplate rabbitTemplate;
    private final Random random;
    private final DeviceIdCache deviceIdCache;
    
    @Value("${app.queue.name}")
    private String queueName;

    /**
     * Generates and sends sensor readings for all cached devices.
     * Runs every 1 minute (60000ms).
     * 
     * Best Practices:
     * - Uses streams for better error handling
     * - Sends SensorData objects directly (RabbitTemplate auto-serializes)
     * - Continues processing even if one device fails
     * - Proper error logging per device
     */
    @Scheduled(fixedRate = 60000) // 1 minute
    public void sendSensorReading() {
        CopyOnWriteArrayList<UUID> deviceIds = deviceIdCache.getDeviceIds();
        
        if (deviceIds.isEmpty()) {
            log.debug("No device IDs found in cache");
            return;
        }

        deviceIds.stream()
                .forEach(deviceId -> {
                    try {
                        generateAndSendSensorReading(deviceId);
                    } catch (Exception e) {
                        log.error("Failed to send sensor reading for device {}: {}", deviceId, e.getMessage());
                    }
                });
    }

    private void generateAndSendSensorReading(UUID deviceId) {
        SensorData sensorData = new SensorData(
                deviceId,
                20 + random.nextDouble() * 10,
                Instant.now()
        );

        rabbitTemplate.convertAndSend(queueName, sensorData);
        
        log.debug("Sent sensor reading for device {}: measurement={}, timestamp={}", 
                deviceId, sensorData.measurement(), sensorData.timestamp());
    }
}
