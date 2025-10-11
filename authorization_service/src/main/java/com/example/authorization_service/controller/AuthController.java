package com.example.authorization_service.controller;

import com.example.authorization_service.model.dtos.AuthRequest;
import com.example.authorization_service.model.dtos.AuthResponse;
import com.example.authorization_service.model.dtos.RegisterRequest;
import com.example.authorization_service.model.dtos.UserDTO;
import com.example.authorization_service.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UserDTO> register(
            @Valid @RequestBody RegisterRequest registerRequest) {
        log.info("Received request to register user: {}", registerRequest);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(authService.register(registerRequest));
    }

   @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody AuthRequest authRequest) {
        log.info("Received request to login user: {}", authRequest);
        return ResponseEntity.ok(authService.authenticate(authRequest));
   }
}
