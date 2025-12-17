package com.example.devicedatasimulator.services;

import com.example.devicedatasimulator.entities.SensorData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
@RequiredArgsConstructor
@Slf4j
public class SensorReadingProducer {
    private final RabbitTemplate rabbitTemplate;
    private final Random random;
    private final DeviceIdCache deviceIdCache;
    
    @Value("${app.queue.name}")
    private String queueName;

    @Scheduled(fixedRate =  10000) // 10 seconds - with 6 readings aggregated = ~1 minute per notification check
    public void sendSensorReading() {
        CopyOnWriteArrayList<String> deviceSerials = deviceIdCache.getDeviceSerials();
        
        if (deviceSerials.isEmpty()) {
            log.debug("No device serials found in cache");
            return;
        }

        deviceSerials
                .forEach(serial -> {
                    try {
                        generateAndSendSensorReading(serial);
                    } catch (Exception e) {
                        log.error("Failed to send sensor reading for device serial {}: {}", serial, e.getMessage());
                    }
                });
    }

    private void generateAndSendSensorReading(String serial) {
        // Generate higher values (50-100) to make it easier to exceed maximum consumption thresholds
        // This makes testing notifications faster
        SensorData sensorData = new SensorData(
                serial,
                50 + random.nextDouble() * 50, // Range: 50-100 instead of 20-30
                Instant.now()
        );

        rabbitTemplate.convertAndSend(queueName, sensorData);
        
        log.debug("Sent sensor reading for device serial {}: measurement={}, timestamp={}", 
                serial, sensorData.measurement(), sensorData.timestamp());
    }
}
