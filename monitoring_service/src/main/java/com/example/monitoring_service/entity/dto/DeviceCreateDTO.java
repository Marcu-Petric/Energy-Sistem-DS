package com.example.monitoring_service.entity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeviceCreateDTO {

    @NotBlank(message = "Device serial must not be blank")
    private String serial;

    @NotBlank(message = "Username must not be blank")
    private String username;
}
