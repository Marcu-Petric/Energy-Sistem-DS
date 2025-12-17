package com.example.monitoring_service.service;

import com.example.monitoring_service.entity.DeviceEntity;
import com.example.monitoring_service.entity.dto.DeviceCreateDTO;
import com.example.monitoring_service.entity.dto.DeviceNameUpdateDTO;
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
        log.debug("Creating device {} for user {}", deviceCreateDTO.getSerial(), deviceCreateDTO.getUsername());
        DeviceEntity deviceEntity = new DeviceEntity();
        deviceEntity.setSerial(deviceCreateDTO.getSerial());
        deviceEntity.setUsername(deviceCreateDTO.getUsername());

        var device =  deviceRepository.save(deviceEntity);
        log.debug("Device {} created for user {}", device.getSerial(), device.getUsername());
        return new DeviceCreateDTO(device.getSerial(), device.getUsername());
    }

    public void deleteBySerial(String serial) {
        log.debug("Deleting device with serial {} and all its measurements", serial);
        DeviceEntity device = deviceRepository.findBySerial(serial)
                .orElseThrow(() -> new EntityNotFoundException("Device with serial " + serial + " not found"));
        
        deviceRepository.delete(device);
        log.debug("Device with serial {} deleted", serial);
    }

    public DeviceEntity updateName(String serial, DeviceNameUpdateDTO deviceNameUpdateDTO) {
        log.debug("Updating name for device with serial {} to {}", serial, deviceNameUpdateDTO.getName());
        DeviceEntity device = deviceRepository.findBySerial(serial)
                .orElseThrow(() -> new EntityNotFoundException("Device with serial " + serial + " not found"));
        
        device.setName(deviceNameUpdateDTO.getName());
        DeviceEntity updatedDevice = deviceRepository.save(device);
        log.debug("Device with serial {} name updated to {}", serial, updatedDevice.getName());
        return updatedDevice;
    }
}
