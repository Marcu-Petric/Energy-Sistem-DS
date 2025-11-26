package com.example.device_management.model.dtos;

import com.example.device_management.model.dtos.validators.annotation.MaxConsumptionLimit;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating devices by regular users.
 * userId is not included - it will be automatically set from JWT token.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeviceCreateDTO {

    @NotBlank(message = "Device serial must not be blank")
    private String serial;

    @NotBlank(message = "Device name must not be blank")
    private String name;

    @NotNull(message = "Maximum consumption must not be blank")
    @MaxConsumptionLimit(value = 0.1d)
    private Double maximumConsumption;
}

