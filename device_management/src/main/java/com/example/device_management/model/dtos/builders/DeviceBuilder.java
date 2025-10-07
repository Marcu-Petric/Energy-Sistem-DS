package com.example.device_management.model.dtos.builders;

import com.example.device_management.model.DeviceEntity;
import com.example.device_management.model.dtos.DeviceDTO;
import com.example.device_management.model.dtos.DeviceInfoDTO;

public class DeviceBuilder {
    public static DeviceDTO toDeviceDTO(DeviceEntity deviceEntity) {
        return new DeviceDTO(
                deviceEntity.getId(),
                deviceEntity.getUserId(),
                deviceEntity.getName(),
                deviceEntity.getMaximumConsumption()
        );
    }

    public static DeviceInfoDTO toDeviceInfoDTO(DeviceEntity deviceEntity) {
        return new DeviceInfoDTO(
                deviceEntity.getUserId(),
                deviceEntity.getName(),
                deviceEntity.getMaximumConsumption()
        );
    }

    public static DeviceEntity toDeviceEntity(DeviceInfoDTO deviceInfoDTO) {
        var deviceEntity = new DeviceEntity();
        deviceEntity.setUserId(deviceInfoDTO.getUserId());
        deviceEntity.setName(deviceInfoDTO.getName());
        deviceEntity.setMaximumConsumption(deviceInfoDTO.getMaximumConsumption());
        return deviceEntity;
    }
}
