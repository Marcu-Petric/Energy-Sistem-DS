package com.example.device_management.model.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeviceDTO {
    private UUID id;
    private UUID userId;
    private String name;
    private Double maximumConsumption;
}
