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

    @NotBlank(message = "Username must not be blank")
    private String username;

    @NotBlank(message = "Device serial must not be blank")
    private String serial;

    @NotBlank(message = "Device name must not be blank")
    private String name;

    @NotNull(message = "Maximum consumption must not be blank")
    @MaxConsumptionLimit(value = 0.1d)
    private Double maximumConsumption;
}
