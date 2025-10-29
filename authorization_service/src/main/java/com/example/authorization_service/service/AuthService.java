package com.example.authorization_service.service;

import com.example.authorization_service.exception.UserAlreadyExistsException;
import com.example.authorization_service.model.UserEntity;
import com.example.authorization_service.model.builder.UserBuilder;
import com.example.authorization_service.model.dtos.AuthRequest;
import com.example.authorization_service.model.dtos.AuthResponse;
import com.example.authorization_service.model.dtos.RegisterRequest;
import com.example.authorization_service.model.dtos.UserDTO;
import com.example.authorization_service.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserDTO register(RegisterRequest registerRequest) {
        log.info("Registering user {}", registerRequest);
        if(userRepository.existsByUsername(registerRequest.username())) {
            throw new UserAlreadyExistsException("Username " + registerRequest.username() + " already exists");
        }

        var userEntity = UserBuilder.toEntity(
                registerRequest.username(),
                passwordEncoder.encode(registerRequest.password()),
                registerRequest.role()
        );

        var savedUserEntity = userRepository.save(userEntity);
        log.info("User saved {}", savedUserEntity);
        return UserBuilder.toDTO(savedUserEntity);
    }

    public AuthResponse authenticate(AuthRequest authRequest) {
        log.info("Authenticating user {}", authRequest);
        var userEntity = userRepository.findByUsername(authRequest.username())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        if(!passwordEncoder.matches(authRequest.password(), userEntity.getPassword())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        String token = jwtService.generateToken(UserBuilder.toDTO(userEntity));
        return new AuthResponse(token);
    }

    public AuthResponse registerAndAuthenticate(RegisterRequest registerRequest) {
        log.info("Registering and authenticating user {}", registerRequest);

        UserDTO userDTO = this.register(registerRequest);
        
        String token = jwtService.generateToken(userDTO);
        log.info("Generated token for newly registered user: {}", userDTO.username());
        
        return new AuthResponse(token);
    }

    public void deleteUser(UUID id) {
        log.info("Deleting user with id: {}", id);
        if (!userRepository.existsById(id)) {
            log.warn("User with id {} not found, skipping deletion", id);
            return;
        }
        userRepository.deleteById(id);
        log.info("Deleted user with id: {}", id);
    }

    public void rollbackRegistration(String token) {
        log.info("Rolling back registration using token");
        try {
            UserDTO userFromToken = jwtService.getUserFromToken(token);
            UUID userId = userFromToken.id();
            log.info("Token validated, deleting user with id: {} (username: {})", userId, userFromToken.username());
            deleteUser(userId);
        } catch (Exception e) {
            log.error("Failed to rollback registration: Invalid or expired token", e);
            throw new BadCredentialsException("Invalid or expired token for rollback");
        }
    }
}
