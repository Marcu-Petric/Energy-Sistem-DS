package com.example.authorization_service.controller;

import com.example.authorization_service.model.dtos.AuthRequest;
import com.example.authorization_service.model.dtos.AuthResponse;
import com.example.authorization_service.model.dtos.RegisterRequest;
import com.example.authorization_service.model.dtos.RollbackRequest;
import com.example.authorization_service.model.dtos.UserDTO;
import com.example.authorization_service.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "API endpoints for user authentication and account management")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Creates a new user account and returns an authentication token. All registrations default to USER role.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User successfully registered and authenticated"),
            @ApiResponse(responseCode = "400", description = "Invalid registration data"),
            @ApiResponse(responseCode = "409", description = "Username already exists")
    })
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest registerRequest) {
        log.info("Received request to register user: {}", registerRequest);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(authService.registerAndAuthenticate(registerRequest));
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate user", description = "Validates user credentials and returns an authentication token for accessing protected endpoints.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User successfully authenticated"),
            @ApiResponse(responseCode = "401", description = "Invalid username or password")
    })
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody AuthRequest authRequest) {
        log.info("Received request to login user: {}", authRequest);
        return ResponseEntity.ok(authService.authenticate(authRequest));
    }

    @PostMapping("/rollback")
    @Operation(summary = "Rollback user registration", description = "Deletes a user account using the registration token. Used for rolling back failed multi-service registrations.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User successfully deleted"),
            @ApiResponse(responseCode = "400", description = "Invalid or expired token")
    })
    public ResponseEntity<Void> rollbackRegistration(
            @Valid @RequestBody RollbackRequest rollbackRequest) {
        log.info("Received rollback request with token");
        authService.rollbackRegistration(rollbackRequest.getToken());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/user/{id}")
    @Operation(summary = "Delete user by ID", description = "Deletes a user account from the authentication service by user ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User successfully deleted"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        log.info("Received request to delete user with id: {}", id);
        authService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
