package com.example.monitoring_service.entity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeviceRefreshDTO {
    @NotBlank(message = "Device serial must not be blank")
    private String serial;

    @NotBlank(message = "Device name must not be blank")
    private String name;
}
