package com.example.monitoring_service.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class SensorReadingDTO {
    @NotBlank(message = "Serial number is required")
    private String serial;
    @NotNull(message = "Measurement is required")
    private Double measurement;
    @NotNull(message = "Timestamp is required")
    private Instant timestamp;
}
