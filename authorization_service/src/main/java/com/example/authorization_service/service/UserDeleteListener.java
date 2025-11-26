package com.example.authorization_service.service;

import com.example.authorization_service.model.dtos.UserDeleteDTO;
import com.example.authorization_service.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserDeleteListener {

    private final UserRepository userRepository;

    @RabbitListener(queues = "${app.queue.synchronization.authorization-service.delete.name}")
    public void handleUserDelete(UserDeleteDTO userDeleteDTO) {
        log.info("Received user delete request for username: {}", userDeleteDTO.getUsername());
        
        userRepository.findByUsername(userDeleteDTO.getUsername())
                .ifPresentOrElse(
                        user -> {
                            userRepository.delete(user);
                            log.info("Deleted user with username: {}", userDeleteDTO.getUsername());
                        },
                        () -> log.warn("User with username {} does not exist in authorization_service. Ignoring delete.", 
                                userDeleteDTO.getUsername())
                );
    }
}

