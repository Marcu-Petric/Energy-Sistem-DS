package com.example.device_management.model.dtos;

import com.example.device_management.model.dtos.validators.annotation.MaxConsumptionLimit;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeviceInfoDTO {

    @NotBlank(message = "User ID must not be blank")
    private UUID userId;

    @NotBlank(message = "Device name must not be blank")
    private String name;

    @NotNull(message = "Maximum consumption must not be blank")
    @MaxConsumptionLimit(value = 0.1d)
    private Double maximumConsumption;
}
