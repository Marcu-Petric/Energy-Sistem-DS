package com.example.device_management.service;

import com.example.device_management.model.dtos.DeviceDTO;
import com.example.device_management.model.dtos.DeviceInfoDTO;
import com.example.device_management.model.dtos.MaxConsumptionDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DeviceService {
    public List<DeviceDTO> getAllDevices() {
        return null;
    }

    public DeviceDTO findDeviceById(UUID id) {
        return null;
    }

    public DeviceDTO createDevice(@Valid DeviceInfoDTO deviceDTO) {
        return null;
    }

    public void deleteDevice(UUID id) {
    }

    public DeviceDTO updateMaxConsumption(UUID id, @Valid MaxConsumptionDTO maxConsumption) {
        return null;
    }

    public List<DeviceDTO> getDevicesByUser(UUID userId) {
        return null;
    }
}
