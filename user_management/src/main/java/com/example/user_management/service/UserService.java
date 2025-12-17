package com.example.user_management.service;

import com.example.user_management.exception.UserAlreadyExistsException;
import com.example.user_management.model.UserEntity;
import com.example.user_management.model.dtos.UserCreateDTO;
import com.example.user_management.model.dtos.UserDTO;
import com.example.user_management.model.dtos.builders.UserBuilder;
import com.example.user_management.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final UserNameSyncPublisher userNameSyncPublisher;

    public List<UserDTO> getAllUsers() {
        log.info("Getting all users");
        return userRepository.findAll()
                .stream()
                .map(UserBuilder::toUserDTO)
                .toList();
    }

    public UserDTO findUserById(UUID id) {
        log.info("Getting user by id: {}", id);
        var user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(String.format("User with id %s not found", id)));
        log.info("Found user with id {}", id);
        return UserBuilder.toUserDTO(user);
    }

    public UserDTO findUserByUsername(String username) {
        log.info("Getting user by username: {}", username);
        var user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException(String.format("User with username %s not found", username)));
        log.info("Found user with username {}", username);
        return UserBuilder.toUserDTO(user);
    }

    public UserDTO createUser(UserCreateDTO userCreateDTO) {
        log.info("Register user with username: {}", userCreateDTO.getUsername());
        if (userRepository.findByUsername(userCreateDTO.getUsername()).isPresent()) {
            throw new UserAlreadyExistsException(userCreateDTO.getUsername());
        }
        var user = new UserEntity(null, userCreateDTO.getUsername(), userCreateDTO.getName(), userCreateDTO.getBirthdate());
        var savedUser = userRepository.save(user);
        log.info("Saved user: {}", savedUser);
        
        // Send user creation to monitoring service (only username, UUID auto-generated)
        userNameSyncPublisher.publishUserCreate(savedUser.getUsername());
        
        // Send user creation to authorization-service and device-management using existing update queues
        // Listeners will handle creation if user doesn't exist (upsert behavior)
        if (savedUser.getName() != null && !savedUser.getName().isBlank()) {
            userNameSyncPublisher.publishUserCreateToAuthAndDevice(savedUser.getUsername(), savedUser.getName());
        } else {
            // Still send creation message even without name - user will be created, name updated later
            userNameSyncPublisher.publishUserCreateToAuthAndDevice(savedUser.getUsername(), null);
        }
        
        return UserBuilder.toUserDTO(savedUser);
    }

    public UserDTO updateName(UUID id, String name) {
        log.info("Updating name for user with id: {}", id);
        var user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(String.format("User with id %s not found", id)));
        user.setName(name);
        var updatedUser = userRepository.save(user);
        log.info("Updated user name: {}", updatedUser);
        
        if (updatedUser.getName() != null && !updatedUser.getName().isBlank()) {
            userNameSyncPublisher.publishNameUpdate(updatedUser.getUsername(), updatedUser.getName());
        }
        
        return UserBuilder.toUserDTO(updatedUser);
    }

    public UserDTO updateNameByUsername(String username, String name) {
        log.info("Updating name for user with username: {}", username);
        var user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException(String.format("User with username %s not found", username)));
        user.setName(name);
        var updatedUser = userRepository.save(user);
        log.info("Updated user name by username: {}", updatedUser);

        if (updatedUser.getName() != null && !updatedUser.getName().isBlank()) {
            userNameSyncPublisher.publishNameUpdate(updatedUser.getUsername(), updatedUser.getName());
        }

        return UserBuilder.toUserDTO(updatedUser);
    }

    public void deleteUser(UUID id) {
        log.info("Delete user with id: {}", id);
        var user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(String.format("User with id %s not found", id)));
        
        String username = user.getUsername();
        userRepository.delete(user);
        log.info("Deleted user with id: {} (username: {})", id, username);
        
        userNameSyncPublisher.publishUserDelete(username);
    }

    public void deleteUserByUsername(String username) {
        log.info("Delete user with username: {}", username);
        var user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException(String.format("User with username %s not found", username)));

        UUID id = user.getId();
        userRepository.delete(user);
        log.info("Deleted user with id: {} (username: {})", id, username);

        userNameSyncPublisher.publishUserDelete(username);
    }
}
