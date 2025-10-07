package com.example.device_management.model.dtos;

import com.example.device_management.model.dtos.validators.annotation.MaxConsumptionLimit;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MaxConsumptionDTO {

    @NotNull(message = "MaxConsumption value must not be null")
    @MaxConsumptionLimit(value = 0.1d)
    private Double maximumConsumption;
}
