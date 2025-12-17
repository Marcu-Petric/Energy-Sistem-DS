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
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
    }

    @RabbitListener(queues = "sensor.data.queue")
    public void onEvent(byte[] body) {
        try {
            String json = new String(body);
            SensorReadingDTO sensorReading = mapper.readValue(json, SensorReadingDTO.class);
            distributor.forward(sensorReading);

        } catch (Exception e) {
            System.err.println("Error processing sensor reading: " + e.getMessage());
            e.printStackTrace();
        }
    }
}




