package com.example.device_management.service;

import com.example.device_management.model.DeviceEntity;
import com.example.device_management.model.dtos.DeviceDTO;
import com.example.device_management.model.dtos.DeviceInfoDTO;
import com.example.device_management.model.dtos.MaxConsumptionDTO;
import com.example.device_management.model.dtos.builders.DeviceBuilder;
import com.example.device_management.repository.DeviceRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeviceService {

    private final DeviceRepository deviceRepository;

    public List<DeviceDTO> getAllDevices() {
        log.debug("Getting all devices");
        return deviceRepository.findAll()
                .stream()
                .map(DeviceBuilder::toDeviceDTO)
                .toList();
    }

    public DeviceDTO findDeviceById(UUID id) {
        log.debug("Finding device by id {}", id);
        var device = deviceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Device with id %s not found", id)));

        log.debug("Found device {}", device);
        return DeviceBuilder.toDeviceDTO(device);
    }

    public DeviceDTO createDevice(@Valid DeviceInfoDTO deviceDTO) {
        log.debug("Creating device {}", deviceDTO);
        var device = DeviceBuilder.toDeviceEntity(deviceDTO);
        var savedDevice = deviceRepository.save(device);
        log.debug("Created device {}", savedDevice);
        return DeviceBuilder.toDeviceDTO(savedDevice);
    }

    public void deleteDevice(UUID id) {
        log.debug("Deleting device with id {}", id);
        var device = deviceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Device with id %s not found", id)));
        deviceRepository.delete(device);
        log.debug("Deleted device with id {}", id);
    }

    public DeviceDTO updateMaxConsumption(UUID id, @Valid MaxConsumptionDTO maxConsumption) {
       log.debug("Updating max consumption for device with id {} to {}", id, maxConsumption.getMaximumConsumption());
        var device = deviceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Device with id %s not found", id)));
        device.setMaximumConsumption(maxConsumption.getMaximumConsumption());
        var updatedDevice = deviceRepository.save(device);
        log.debug("Updated device {}", updatedDevice);
        return DeviceBuilder.toDeviceDTO(updatedDevice);
    }

    public List<DeviceDTO> getDevicesByUser(UUID userId) {
        log.debug("Getting devices by user id {}", userId);
        return deviceRepository.findByUserId(userId)
                .stream()
                .map(DeviceBuilder::toDeviceDTO)
                .toList();
    }
}
