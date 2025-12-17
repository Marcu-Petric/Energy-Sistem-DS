package com.example.device_management.service;

import com.example.device_management.model.dtos.DeviceCreateDTO;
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
    private final UserService userService;
    private final DeviceSyncPublisher deviceSyncPublisher;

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
        userService.validateUserExists(deviceDTO.getUsername());
        var device = DeviceBuilder.toDeviceEntity(deviceDTO);
        var savedDevice = deviceRepository.save(device);
        log.debug("Created device {}", savedDevice);
        
        deviceSyncPublisher.publishDeviceUpdate(savedDevice.getSerial(), savedDevice.getMaximumConsumption(), savedDevice.getUsername());
        
        return DeviceBuilder.toDeviceDTO(savedDevice);
    }

    public DeviceDTO createDeviceForUser(@Valid DeviceCreateDTO deviceCreateDTO, String username) {
        log.debug("Creating device {} for user {}", deviceCreateDTO, username);

        DeviceInfoDTO deviceInfoDTO = new DeviceInfoDTO(
                username,
                deviceCreateDTO.getSerial(),
                deviceCreateDTO.getName(),
                deviceCreateDTO.getMaximumConsumption()
        );

        var device = DeviceBuilder.toDeviceEntity(deviceInfoDTO);
        var savedDevice = deviceRepository.save(device);
        log.debug("Created device {} for user {}", savedDevice, username);

        deviceSyncPublisher.publishDeviceUpdate(savedDevice.getSerial(), savedDevice.getMaximumConsumption(), savedDevice.getUsername());
        
        return DeviceBuilder.toDeviceDTO(savedDevice);
    }

    public void deleteDevice(UUID id) {
        log.debug("Deleting device with id {}", id);
        var device = deviceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Device with id %s not found", id)));
        
        String serial = device.getSerial();
        deviceRepository.delete(device);
        log.debug("Deleted device with id {}", id);
        
        deviceSyncPublisher.publishDeviceDelete(serial);
    }

    public void deleteMyDevice(UUID deviceId, String username) {
        log.debug("User {} deleting their device with id {}", username, deviceId);

        var device = deviceRepository.findByIdAndUsername(deviceId, username)
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format("Device with id %s not found for user %s", deviceId, username)));

        String serial = device.getSerial();
        deviceRepository.delete(device);
        log.debug("User {} deleted device with id {}", username, deviceId);
        
        deviceSyncPublisher.publishDeviceDelete(serial);
    }

    public DeviceDTO updateMaxConsumption(UUID id, @Valid MaxConsumptionDTO maxConsumption) {
        log.debug("Updating max consumption for device with id {} to {}", id, maxConsumption.getMaximumConsumption());
        var device = deviceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Device with id %s not found", id)));
        device.setMaximumConsumption(maxConsumption.getMaximumConsumption());
        var updatedDevice = deviceRepository.save(device);
        log.debug("Updated device {}", updatedDevice);
        
        deviceSyncPublisher.publishDeviceUpdate(updatedDevice.getSerial(), updatedDevice.getMaximumConsumption(), updatedDevice.getUsername());
        
        return DeviceBuilder.toDeviceDTO(updatedDevice);
    }

    public DeviceDTO updateMaxConsumptionBySerial(String serial, @Valid MaxConsumptionDTO maxConsumption) {
        log.debug("Updating max consumption for device with serial {} to {}", serial, maxConsumption.getMaximumConsumption());
        var device = deviceRepository.findBySerial(serial)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Device with serial %s not found", serial)));
        device.setMaximumConsumption(maxConsumption.getMaximumConsumption());
        var updatedDevice = deviceRepository.save(device);
        log.debug("Updated device by serial {}", updatedDevice);

        deviceSyncPublisher.publishDeviceUpdate(updatedDevice.getSerial(), updatedDevice.getMaximumConsumption(), updatedDevice.getUsername());

        return DeviceBuilder.toDeviceDTO(updatedDevice);
    }

    public DeviceDTO updateMyDeviceMaxConsumption(UUID deviceId, String username, @Valid MaxConsumptionDTO maxConsumption) {
        log.debug("User {} updating max consumption for their device {} to {}",
                username, deviceId, maxConsumption.getMaximumConsumption());

        var device = deviceRepository.findByIdAndUsername(deviceId, username)
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format("Device with id %s not found for user %s", deviceId, username)));

        device.setMaximumConsumption(maxConsumption.getMaximumConsumption());
        var updatedDevice = deviceRepository.save(device);
        log.debug("User {} updated device {}", username, updatedDevice);
        
        deviceSyncPublisher.publishDeviceUpdate(updatedDevice.getSerial(), updatedDevice.getMaximumConsumption(), updatedDevice.getUsername());
        
        return DeviceBuilder.toDeviceDTO(updatedDevice);
    }

    public DeviceDTO updateMyDeviceMaxConsumptionBySerial(String serial, String username, @Valid MaxConsumptionDTO maxConsumption) {
        log.debug("User {} updating max consumption for their device with serial {} to {}",
                username, serial, maxConsumption.getMaximumConsumption());

        var device = deviceRepository.findBySerialAndUsername(serial, username)
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format("Device with serial %s not found for user %s", serial, username)));

        device.setMaximumConsumption(maxConsumption.getMaximumConsumption());
        var updatedDevice = deviceRepository.save(device);
        log.debug("User {} updated device by serial {}", username, updatedDevice);

        deviceSyncPublisher.publishDeviceUpdate(updatedDevice.getSerial(), updatedDevice.getMaximumConsumption(), updatedDevice.getUsername());

        return DeviceBuilder.toDeviceDTO(updatedDevice);
    }

    public List<DeviceDTO> getDevicesByUser(String username) {
        log.debug("Getting devices by username {}", username);
        return deviceRepository.findByUsername(username)
                .stream()
                .map(DeviceBuilder::toDeviceDTO)
                .toList();
    }
}
