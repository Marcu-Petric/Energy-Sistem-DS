package com.example.user_management.service;

import com.example.user_management.model.UserEntity;
import com.example.user_management.model.dtos.UserUpdateDTO;
import com.example.user_management.repository.UserRepository;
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
    private final UserNameSyncPublisher userNameSyncPublisher;

    @RabbitListener(queues = "${app.queue.synchronization.user-management.name}")
    public void handleUserUpdate(UserUpdateDTO userUpdateDTO) {
        log.info("Received user update for username: {}", userUpdateDTO.getUsername());
        
        UserEntity user = userRepository.findByUsername(userUpdateDTO.getUsername())
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format("User with username %s not found", userUpdateDTO.getUsername())));
        
        user.setName(userUpdateDTO.getName());
        user.setBirthdate(userUpdateDTO.getBirthdate());
        
        userRepository.save(user);
        log.info("Updated user profile for username: {}", userUpdateDTO.getUsername());
        
        if (userUpdateDTO.getName() != null && !userUpdateDTO.getName().isBlank()) {
            userNameSyncPublisher.publishNameUpdate(userUpdateDTO.getUsername(), userUpdateDTO.getName());
        }
    }
}

