package com.example.devicedatasimulator.entities;


import java.time.Instant;

public record SensorData(
        String serial,
        Double measurement,
        Instant timestamp
) {}

