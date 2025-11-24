package com.example.monitoring_service.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MeasurementDTO {
    private UUID id;
    private String serial;
    private Double value;
    private Instant timestamp;
}

