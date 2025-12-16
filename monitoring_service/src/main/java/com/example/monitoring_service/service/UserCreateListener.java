package com.example.monitoring_service.service;

import com.example.monitoring_service.entity.dto.UserCreateDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserCreateListener {

    private final UserService userService;

    @RabbitListener(queues = "${app.queue.synchronization.monitoring-service.user.name}")
    public void handleUserCreate(UserCreateDTO userCreateDTO) {
        log.info("Received user creation message for username: {}", userCreateDTO.getUsername());
        userService.createUser(userCreateDTO);
    }
}

