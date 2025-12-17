package com.example.monitoring_service.service;

import com.example.monitoring_service.entity.UserEntity;
import com.example.monitoring_service.entity.dto.UserCreateDTO;
import com.example.monitoring_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public UserEntity createUser(UserCreateDTO userCreateDTO) {
        log.info("Creating user in monitoring service: username={}", userCreateDTO.getUsername());
        
        if (userRepository.existsByUsername(userCreateDTO.getUsername())) {
            log.warn("User with username {} already exists in monitoring service", userCreateDTO.getUsername());
            return userRepository.findByUsername(userCreateDTO.getUsername())
                    .orElseThrow(() -> new RuntimeException("User exists but not found"));
        }
        
        UserEntity user = new UserEntity();
        user.setUsername(userCreateDTO.getUsername());
        
        UserEntity savedUser = userRepository.save(user);
        log.info("User created in monitoring service: id={}, username={}", savedUser.getId(), savedUser.getUsername());
        
        return savedUser;
    }
}

