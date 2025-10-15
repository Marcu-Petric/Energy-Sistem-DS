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

}
