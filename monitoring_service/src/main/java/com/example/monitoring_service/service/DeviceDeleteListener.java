package com.example.monitoring_service.service;

import com.example.monitoring_service.entity.dto.DeviceDeleteDTO;
import com.example.monitoring_service.repository.DeviceRepository;
import com.example.monitoring_service.repository.MeasurementRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeviceDeleteListener {

    private final DeviceRepository deviceRepository;
    private final MeasurementRepository measurementRepository;

    @RabbitListener(queues = "${app.queue.synchronization.monitoring-service.delete.name}")
    @Transactional
    public void handleDeviceDelete(DeviceDeleteDTO deviceDeleteDTO) {
        log.info("Received device delete request for serial: {}", deviceDeleteDTO.getSerial());
        
        String serial = deviceDeleteDTO.getSerial();
        
        if (!deviceRepository.existsBySerial(serial)) {
            log.warn("Device with serial {} does not exist in monitoring_service. Ignoring delete.", serial);
            return;
        }
        
        deleteDeviceAndMeasurements(serial);
        
        log.info("Successfully deleted device with serial {} and all its measurements", serial);
    }

    private void deleteDeviceAndMeasurements(String serial) {
        measurementRepository.deleteBySerial(serial);
        log.debug("Deleted all measurements for serial: {}", serial);
        
        deviceRepository.findBySerial(serial)
                .ifPresentOrElse(
                        device -> {
                            deviceRepository.delete(device);
                            log.debug("Deleted device with serial: {}", serial);
                        },
                        () -> log.warn("Device with serial {} not found for deletion", serial)
                );
    }
}

