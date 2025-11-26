package com.example.device_management.service;

import com.example.device_management.model.UserEntity;
import com.example.device_management.model.dtos.UserDTO;
import com.example.device_management.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;

    public UserDTO createUser(@Valid UserDTO userDTO) {
        log.debug("Creating user {}", userDTO);
        var savedUser = userRepository.save(new UserEntity(null, userDTO.getUsername(), null));
        log.debug("Created user {}", savedUser);
        return new UserDTO(savedUser.getId(), savedUser.getUsername(), savedUser.getFullName());
    }

    public void validateUserExists(String username) {
        if (!userRepository.existsByUsername(username)) {
            throw new EntityNotFoundException(String.format("User with username %s not found", username));
        }
    }
}
