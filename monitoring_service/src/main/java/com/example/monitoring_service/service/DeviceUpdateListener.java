package com.example.monitoring_service.service;

import com.example.monitoring_service.entity.DeviceEntity;
import com.example.monitoring_service.entity.dto.DeviceUpdateDTO;
import com.example.monitoring_service.repository.DeviceRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeviceUpdateListener {

    private final DeviceRepository deviceRepository;

    @RabbitListener(queues = "${app.queue.synchronization.monitoring-service.name}")
    public void handleDeviceUpdate(DeviceUpdateDTO deviceUpdateDTO) {
        log.info("Received device update for serial: {} with maximumConsumption: {} for user: {}", 
                deviceUpdateDTO.getSerial(), deviceUpdateDTO.getMaximumConsumption(), deviceUpdateDTO.getUsername());
        
        // Validate required fields - reject invalid messages early to prevent DB errors
        if (deviceUpdateDTO.getSerial() == null || deviceUpdateDTO.getSerial().isBlank()) {
            log.error("Rejecting device update: serial is null or blank");
            return;
        }
        
        if (deviceUpdateDTO.getUsername() == null || deviceUpdateDTO.getUsername().isBlank()) {
            log.error("Rejecting device update for serial {}: username is null or blank (required by DB constraint)", 
                    deviceUpdateDTO.getSerial());
            return;
        }
        
        // Find or create device (upsert behavior)
        DeviceEntity device = deviceRepository.findBySerial(deviceUpdateDTO.getSerial())
                .orElseGet(() -> {
                    log.info("Device with serial {} not found in monitoring_service, creating new device for user {}", 
                            deviceUpdateDTO.getSerial(), deviceUpdateDTO.getUsername());
                    DeviceEntity newDevice = new DeviceEntity();
                    newDevice.setSerial(deviceUpdateDTO.getSerial());
                    newDevice.setUsername(deviceUpdateDTO.getUsername());
                    return deviceRepository.save(newDevice);
                });
        
        // Update device properties (only if not null)
        if (deviceUpdateDTO.getMaximumConsumption() != null) {
            device.setMaximumConsumption(deviceUpdateDTO.getMaximumConsumption());
        }
        device.setUsername(deviceUpdateDTO.getUsername()); // Always update username (required)
        deviceRepository.save(device);
        
        log.info("Updated maximumConsumption to {} and username to {} for device with serial: {}", 
                deviceUpdateDTO.getMaximumConsumption(), deviceUpdateDTO.getUsername(), deviceUpdateDTO.getSerial());
    }
}

