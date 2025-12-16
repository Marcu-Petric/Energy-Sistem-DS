package com.example.monitoring_service.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeviceUpdateDTO {
    @NotBlank(message = "Serial must not be blank")
    private String serial;

    @NotNull(message = "Maximum consumption must not be null")
    private Double maximumConsumption;

    @NotBlank(message = "Username must not be blank")
    private String username;
}
