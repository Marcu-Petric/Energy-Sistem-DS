package com.example.customersupportmicroservice.model.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OverconsumptionNotificationDTO {
    @NotBlank(message = "Username must not be blank")
    private String username;

    @NotBlank(message = "Device serial must not be blank")
    private String deviceSerial;

    @NotNull(message = "Consumption value must not be null")
    private Double consumptionValue;
}

