package com.example.user_management.service;

import com.example.user_management.exception.UserAlreadyExistsException;
import com.example.user_management.model.dtos.ChangePasswordDTO;
import com.example.user_management.model.dtos.UserDTO;
import com.example.user_management.model.dtos.UserInfoDTO;
import com.example.user_management.model.dtos.builders.UserBuilder;
import com.example.user_management.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public List<UserDTO> getAllUsers() {
        log.info("Getting all users");
        return userRepository.findAll()
                .stream()
                .map(UserBuilder::toUserDTO)
                .toList();
    }

    public UserDTO registerUser(UserInfoDTO userInfoDTO) {
        log.info("Register user: {}", userInfoDTO.getUsername());
        if(userRepository.findByUsername(userInfoDTO.getUsername()).isPresent()) {
            throw new UserAlreadyExistsException("Username already exists");
        }
        var user = UserBuilder.toUserEntity(userInfoDTO);
        user.setPassword(passwordEncoder.encode(userInfoDTO.getPassword()));
        var savedUser = userRepository.save(user);
        log.info("Saved user: {}", savedUser);
        return UserBuilder.toUserDTO(savedUser);
    }

    public UserDTO updatePassword(UUID id, ChangePasswordDTO changePasswordDTO) {
        log.info("Update password for user with id: {}", id);
        var user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));
        if(!passwordEncoder.matches(changePasswordDTO.getOldPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Old password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(changePasswordDTO.getNewPassword()));
        var updatedUser = userRepository.save(user);
        log.info("Updated user: {}", updatedUser);
        return UserBuilder.toUserDTO(updatedUser);
    }

}
