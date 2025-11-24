package com.example.devicedatasimulator.config;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class RabbitConnectionLogger {

    @Value("${spring.rabbitmq.host}")
    private String rabbitHost;

    @Value("${spring.rabbitmq.port}")
    private int rabbitPort;

    @PostConstruct
    public void logConnectionDetails() {
        log.info("RabbitMQ connection configured: host={}, port={}", rabbitHost, rabbitPort);
        if ("rabbitmq".equals(rabbitHost)) {
            log.warn("WARNING: Connecting to 'rabbitmq' hostname. If running locally, this should be 'localhost'. " +
                    "Check your RABBITMQ_HOST environment variable or IntelliJ run configuration.");
        }
    }
}

