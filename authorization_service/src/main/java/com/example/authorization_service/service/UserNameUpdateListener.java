package com.example.authorization_service.service;

import com.example.authorization_service.model.UserEntity;
import com.example.authorization_service.model.dtos.UserNameUpdateDTO;
import com.example.authorization_service.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserNameUpdateListener {

    private final UserRepository userRepository;

    @RabbitListener(queues = "${app.queue.synchronization.authorization-service.name}")
    public void handleUserNameUpdate(UserNameUpdateDTO userNameUpdateDTO) {
        log.info("Received name update for username: {} with name: {}", 
                userNameUpdateDTO.getUsername(), userNameUpdateDTO.getName());
        
        UserEntity user = userRepository.findByUsername(userNameUpdateDTO.getUsername())
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format("User with username %s not found", userNameUpdateDTO.getUsername())));
        
        user.setName(userNameUpdateDTO.getName());
        userRepository.save(user);
        
        log.info("Updated name to '{}' for user with username: {}", 
                userNameUpdateDTO.getName(), userNameUpdateDTO.getUsername());
    }
}

