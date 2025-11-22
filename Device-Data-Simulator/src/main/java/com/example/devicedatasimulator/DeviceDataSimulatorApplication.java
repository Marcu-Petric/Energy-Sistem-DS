package com.example.devicedatasimulator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main application class.
 * @EnableScheduling enables @Scheduled annotations for periodic tasks
 */
@SpringBootApplication
@EnableScheduling
public class DeviceDataSimulatorApplication {

    public static void main(String[] args) {
        SpringApplication.run(DeviceDataSimulatorApplication.class, args);
    }

}
