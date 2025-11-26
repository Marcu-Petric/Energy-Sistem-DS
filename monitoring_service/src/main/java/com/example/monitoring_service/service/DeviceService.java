package com.example.monitoring_service.service;

import com.example.monitoring_service.entity.DeviceEntity;
import com.example.monitoring_service.entity.dto.DeviceCreateDTO;
import com.example.monitoring_service.entity.dto.DeviceUpdateDTO;
import com.example.monitoring_service.repository.DeviceRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeviceService {

    private final DeviceRepository deviceRepository;

    public List<String> getAllSerial() {
        log.debug("Getting all devices");
        return deviceRepository.findAll()
                .stream()
                .map(DeviceEntity::getSerial)
                .toList();
    }

    public DeviceCreateDTO create(DeviceCreateDTO deviceCreateDTO) {
        log.debug("Creating device {}", deviceCreateDTO.getSerial());
        DeviceEntity deviceEntity = new DeviceEntity();
        deviceEntity.setSerial(deviceCreateDTO.getSerial());

        var device =  deviceRepository.save(deviceEntity);
        log.debug("Device {} created", device.getSerial());
        return new DeviceCreateDTO(device.getSerial());
    }

    public void deleteBySerial(String serial) {
        log.debug("Deleting device with serial {} and all its measurements", serial);
        DeviceEntity device = deviceRepository.findBySerial(serial)
                .orElseThrow(() -> new EntityNotFoundException("Device with serial " + serial + " not found"));
        
        deviceRepository.delete(device);
        log.debug("Device with serial {} deleted", serial);
    }

    // Name is no longer stored in monitoring_service; only serial and maximumConsumption are tracked.
}
