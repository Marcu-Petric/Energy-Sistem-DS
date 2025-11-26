package com.example.user_management.controller;

import com.example.user_management.model.dtos.UpdateNameDTO;
import com.example.user_management.model.dtos.UserCreateDTO;
import com.example.user_management.model.dtos.UserDTO;
import com.example.user_management.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Validated
@Slf4j
@Tag(name = "User Management", description = "API endpoints for managing user profiles")
public class UserController {

    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all users", description = "Retrieves a list of all users in the system. Admin only.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list of users"),
            @ApiResponse(responseCode = "403", description = "Access denied - Admin role required")
    })
    public ResponseEntity<List<UserDTO>> getUsers() {
        log.info("Get all users request received on /users endpoint");
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Get current user profile", description = "Retrieves the profile of the currently authenticated user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved user profile"),
            @ApiResponse(responseCode = "401", description = "User not authenticated")
    })
    public ResponseEntity<UserDTO> getCurrentUser(HttpServletRequest request) {
        String userIdStr = request.getHeader("X-User-ID");
        String username = request.getHeader("X-Username");
        UUID userId = UUID.fromString(userIdStr);
        log.info("User '{}' (ID: {}) requested own data", username, userId);
        return ResponseEntity.ok(userService.findUserById(userId));
    }

    @GetMapping("{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get user by ID", description = "Retrieves a specific user's profile by their ID. Admin only.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved user"),
            @ApiResponse(responseCode = "403", description = "Access denied - Admin role required"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<UserDTO> getUserById(@PathVariable("id") UUID id) {
        log.info("Get user by id request received on /users/{} endpoint", id);
        return ResponseEntity.ok(userService.findUserById(id));
    }

    @GetMapping("/by-username/{username}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get user by username", description = "Retrieves a specific user's profile by their username. Admin only.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved user"),
            @ApiResponse(responseCode = "403", description = "Access denied - Admin role required"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<UserDTO> getUserByUsername(@PathVariable("username") String username) {
        log.info("Get user by username request received on /users/by-username/{} endpoint", username);
        return ResponseEntity.ok(userService.findUserByUsername(username));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Create user profile", description = "Creates a new user profile. Used during registration to create user profile after authentication.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User profile successfully created"),
            @ApiResponse(responseCode = "400", description = "Invalid user data")
    })
    public ResponseEntity<UserDTO> createUser(
            @Valid @RequestBody UserCreateDTO userCreateDTO) {
        log.info("Create user request received on /users endpoint with data: {}", userCreateDTO);
        UserDTO createdUser = userService.createUser(userCreateDTO);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{username}")
                .buildAndExpand(createdUser.getUsername())
                .toUri();

        return ResponseEntity.status(HttpStatus.CREATED)
                .location(location)
                .body(createdUser);
    }

    @DeleteMapping("/me")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Delete own account", description = "Allows users to delete their own account. Used for rollback during registration.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Account successfully deleted"),
            @ApiResponse(responseCode = "401", description = "User not authenticated")
    })
    public ResponseEntity<Void> deleteMe(HttpServletRequest request) {
        String userIdStr = request.getHeader("X-User-ID");
        String username = request.getHeader("X-Username");
        UUID userId = UUID.fromString(userIdStr);
        log.info("User '{}' (ID: {}) deleting their own account", username, userId);
        userService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete user by ID", description = "Deletes a user account by ID. Admin only.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User successfully deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied - Admin role required"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id, HttpServletRequest request) {
        String adminUsername = request.getHeader("X-Username");
        log.info("ADMIN '{}' deleting user with id: {}", adminUsername, id);
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/by-username/{username}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete user by username", description = "Deletes a user account by username. Admin only.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User successfully deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied - Admin role required"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<Void> deleteUserByUsername(@PathVariable String username, HttpServletRequest request) {
        String adminUsername = request.getHeader("X-Username");
        log.info("ADMIN '{}' deleting user with username: {}", adminUsername, username);
        userService.deleteUserByUsername(username);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/name")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update user name", description = "Updates the name of a user by their ID. Admin only.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User name successfully updated"),
            @ApiResponse(responseCode = "400", description = "Invalid name data"),
            @ApiResponse(responseCode = "403", description = "Access denied - Admin role required"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<UserDTO> updateUserName(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateNameDTO updateNameDTO,
            HttpServletRequest request) {
        String adminUsername = request.getHeader("X-Username");
        log.info("ADMIN '{}' updating name for user with id: {}", adminUsername, id);
        return ResponseEntity.ok(userService.updateName(id, updateNameDTO.getName()));
    }

    @PatchMapping("/by-username/{username}/name")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update user name by username", description = "Updates the name of a user by their username. Admin only.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User name successfully updated"),
            @ApiResponse(responseCode = "400", description = "Invalid name data"),
            @ApiResponse(responseCode = "403", description = "Access denied - Admin role required"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<UserDTO> updateUserNameByUsername(
            @PathVariable String username,
            @Valid @RequestBody UpdateNameDTO updateNameDTO,
            HttpServletRequest request) {
        String adminUsername = request.getHeader("X-Username");
        log.info("ADMIN '{}' updating name for user with username: {}", adminUsername, username);
        return ResponseEntity.ok(userService.updateNameByUsername(username, updateNameDTO.getName()));
    }

}
