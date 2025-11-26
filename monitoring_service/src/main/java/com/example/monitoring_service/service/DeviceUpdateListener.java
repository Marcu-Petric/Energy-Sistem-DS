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
        log.info("Received device update for serial: {} with maximumConsumption: {}", 
                deviceUpdateDTO.getSerial(), deviceUpdateDTO.getMaximumConsumption());
        
        if (!deviceRepository.existsBySerial(deviceUpdateDTO.getSerial())) {
            log.warn("Device with serial {} does not exist in monitoring_service. " +
                    "Device must be created via FE first. Ignoring update.", deviceUpdateDTO.getSerial());
            return;
        }
        
        DeviceEntity device = deviceRepository.findBySerial(deviceUpdateDTO.getSerial())
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format("Device with serial %s not found", deviceUpdateDTO.getSerial())));
        
        device.setMaximumConsumption(deviceUpdateDTO.getMaximumConsumption());
        deviceRepository.save(device);
        
        log.info("Updated maximumConsumption to {} for device with serial: {}", 
                deviceUpdateDTO.getMaximumConsumption(), deviceUpdateDTO.getSerial());
    }
}

