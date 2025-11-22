package com.example.devicedatasimulator.config;

import lombok.Getter;
import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Value("${app.queue.name}")
    private String queueName;

    @Bean
    public Queue sensorDataQueue() {
        return new Queue(queueName, true);
    }
}
