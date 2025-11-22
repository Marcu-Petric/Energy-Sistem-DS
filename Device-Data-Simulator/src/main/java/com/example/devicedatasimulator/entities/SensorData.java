package com.example.devicedatasimulator.entities;


import java.time.Instant;
import java.util.UUID;

public record SensorData(
        UUID deviceID,
        double measurement,
        Instant timestamp
) {}

