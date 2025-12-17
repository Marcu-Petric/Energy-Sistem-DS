package com.example.loadbalancer.dataCollection;

import com.example.loadbalancer.model.SensorReadingDTO;
import com.example.loadbalancer.service.DistributionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class EventListener {

    private final DistributionService distributor;
    private final ObjectMapper mapper;

    public EventListener(DistributionService distributor) {
        this.distributor = distributor;
        // Configure ObjectMapper to handle Java 8 date/time types
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
    }

    @RabbitListener(queues = "sensor.data.queue")
    public void onEvent(byte[] body) {
        try {
            String json = new String(body);
            SensorReadingDTO sensorReading = mapper.readValue(json, SensorReadingDTO.class);

            // Too many prints - uncomment for debugging
            // System.out.println("Received message from sensor.data.queue: " + json);

            distributor.forward(sensorReading);

        } catch (Exception e) {
            System.err.println("Error processing sensor reading: " + e.getMessage());
            e.printStackTrace();
        }
    }
}




