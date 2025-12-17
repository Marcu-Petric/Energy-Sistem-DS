package com.example.device_management.service;

import com.example.device_management.model.dtos.DeviceDeleteDTO;
import com.example.device_management.model.dtos.DeviceSyncDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeviceSyncPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${app.exchange.synchronization.name}")
    private String exchangeName;

    @Value("${app.queue.synchronization.monitoring-service.routing-key}")
    private String routingKey;

    @Value("${app.queue.synchronization.monitoring-service.delete.routing-key}")
    private String deleteRoutingKey;

    public void publishDeviceUpdate(String serial, Double maximumConsumption, String username) {
        DeviceSyncDTO deviceSyncDTO = new DeviceSyncDTO(serial, maximumConsumption, username);
        
        log.info("Publishing device update to monitoring_service: serial={}, maximumConsumption={}, username={}", 
                serial, maximumConsumption, username);
        
        rabbitTemplate.convertAndSend(exchangeName, routingKey, deviceSyncDTO);
        
        log.debug("Device update message sent successfully");
    }

    public void publishDeviceDelete(String serial) {
        DeviceDeleteDTO deviceDeleteDTO = new DeviceDeleteDTO(serial);
        
        log.info("Publishing device delete to monitoring_service: serial={}", serial);
        
        rabbitTemplate.convertAndSend(exchangeName, deleteRoutingKey, deviceDeleteDTO);
        
        log.debug("Device delete message sent successfully");
    }
}

