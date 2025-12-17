package com.example.user_management.service;

import com.example.user_management.model.dtos.UserCreateSyncDTO;
import com.example.user_management.model.dtos.UserDeleteDTO;
import com.example.user_management.model.dtos.UserNameUpdateDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserNameSyncPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${app.exchange.synchronization.name}")
    private String exchangeName;

    @Value("${app.queue.synchronization.authorization-service.routing-key}")
    private String authorizationRoutingKey;

    @Value("${app.queue.synchronization.device-management.routing-key}")
    private String deviceManagementRoutingKey;

    @Value("${app.queue.synchronization.authorization-service.delete.routing-key}")
    private String authorizationDeleteRoutingKey;

    @Value("${app.queue.synchronization.device-management.delete.routing-key}")
    private String deviceManagementDeleteRoutingKey;

    @Value("${app.queue.synchronization.monitoring-service.user.routing-key}")
    private String monitoringServiceUserRoutingKey;

    public void publishNameUpdate(String username, String name) {
        UserNameUpdateDTO userNameUpdateDTO = new UserNameUpdateDTO(username, name);
        
        log.info("Publishing name update for username: {} to authorization_service and device_management", username);
        
        rabbitTemplate.convertAndSend(exchangeName, authorizationRoutingKey, userNameUpdateDTO);
        rabbitTemplate.convertAndSend(exchangeName, deviceManagementRoutingKey, userNameUpdateDTO);
        
        log.debug("Name update messages sent successfully");
    }

    public void publishUserDelete(String username) {
        UserDeleteDTO userDeleteDTO = new UserDeleteDTO(username);
        
        log.info("Publishing user delete for username: {} to authorization_service and device_management", username);
        
        rabbitTemplate.convertAndSend(exchangeName, authorizationDeleteRoutingKey, userDeleteDTO);
        rabbitTemplate.convertAndSend(exchangeName, deviceManagementDeleteRoutingKey, userDeleteDTO);
        
        log.debug("User delete messages sent successfully");
    }

    public void publishUserCreate(String username) {
        UserCreateSyncDTO userCreateSyncDTO = new UserCreateSyncDTO(username);
        
        log.info("Publishing user creation for username: {} to monitoring_service", username);
        
        rabbitTemplate.convertAndSend(exchangeName, monitoringServiceUserRoutingKey, userCreateSyncDTO);
        
        log.debug("User creation message sent successfully");
    }

    public void publishUserCreateToAuthAndDevice(String username, String name) {
        // Use the existing update queue - listeners will handle creation if user doesn't exist
        UserNameUpdateDTO userNameUpdateDTO = new UserNameUpdateDTO(username, name);
        
        log.info("Publishing user creation for username: {} to authorization_service and device_management", username);
        
        rabbitTemplate.convertAndSend(exchangeName, authorizationRoutingKey, userNameUpdateDTO);
        rabbitTemplate.convertAndSend(exchangeName, deviceManagementRoutingKey, userNameUpdateDTO);
        
        log.debug("User creation messages sent successfully");
    }
}

