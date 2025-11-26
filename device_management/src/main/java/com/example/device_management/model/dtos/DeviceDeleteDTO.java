package com.example.device_management.model.dtos;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeviceDeleteDTO {
    @NotBlank(message = "Serial must not be blank")
    private String serial;
}

