package com.example.monitoring_service.entity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeviceUpdateDTO {
    @NotBlank(message = "Device name must not be blank")
    private String name;
}

