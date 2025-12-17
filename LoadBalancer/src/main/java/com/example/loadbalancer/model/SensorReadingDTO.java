package com.example.loadbalancer.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SensorReadingDTO {
    @JsonProperty("serial")
    private String serial;
    
    @JsonProperty("measurement")
    private Double measurement;
    
    @JsonProperty("timestamp")
    private Instant timestamp;
    
    // Explicit getter to ensure it's available (Lombok should generate this, but adding for safety)
    public String getSerial() {
        return serial;
    }
}




