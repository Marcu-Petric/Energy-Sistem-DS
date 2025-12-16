package com.example.device_management.service;

import com.example.device_management.model.UserEntity;
import com.example.device_management.model.dtos.UserUpdateDTO;
import com.example.device_management.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserUpdateListener {

    private final UserRepository userRepository;

    @RabbitListener(queues = "${app.queue.synchronization.device-management.name}")
    public void handleUserUpdate(UserUpdateDTO userUpdateDTO) {
        log.info("Received user update for username: {}", userUpdateDTO.getUsername());
        
        // Find or create user (upsert behavior)
        UserEntity user = userRepository.findByUsername(userUpdateDTO.getUsername())
                .orElseGet(() -> {
                    log.info("User with username {} not found in device-management, creating new user", userUpdateDTO.getUsername());
                    UserEntity newUser = new UserEntity(null, userUpdateDTO.getUsername(), null);
                    return userRepository.save(newUser);
                });
        
        if (userUpdateDTO.getName() != null && !userUpdateDTO.getName().isBlank()) {
            user.setFullName(userUpdateDTO.getName());
            userRepository.save(user);
            log.info("Updated full name to '{}' for user with username: {}", 
                    userUpdateDTO.getName(), userUpdateDTO.getUsername());
        } else {
            log.debug("No name provided in update message, skipping name update for username: {}", 
                    userUpdateDTO.getUsername());
        }
    }
}

