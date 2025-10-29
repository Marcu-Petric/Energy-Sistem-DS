package com.example.device_management.service;

import com.example.device_management.model.UserEntity;
import com.example.device_management.model.dtos.DeviceDTO;
import com.example.device_management.model.dtos.DeviceInfoDTO;
import com.example.device_management.model.dtos.UserDTO;
import com.example.device_management.model.dtos.builders.DeviceBuilder;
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
        log.debug("Creating device {}", userDTO);
        var savedUser = userRepository.save(new UserEntity(userDTO.getId()));
        log.debug("Created device {}", savedUser);
        return new UserDTO(savedUser.getId());
    }

    public void validateUserExists(@Valid UUID id) {
        if (!userRepository.existsById(id)) {
            throw new EntityNotFoundException(String.format("User with id %s not found", id));
        }
    }
}
