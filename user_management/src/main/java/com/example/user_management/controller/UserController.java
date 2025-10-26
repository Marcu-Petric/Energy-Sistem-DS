package com.example.user_management.controller;

import com.example.user_management.model.dtos.UserDTO;
import com.example.user_management.service.UserService;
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
public class UserController {

    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserDTO>> getUsers() {
        log.info("Get all users request received on /users endpoint");
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<UserDTO> getCurrentUser(HttpServletRequest request) {
        String userIdStr = request.getHeader("X-User-ID");
        String username = request.getHeader("X-Username");
        UUID userId = UUID.fromString(userIdStr);
        log.info("User '{}' (ID: {}) requested own data", username, userId);
        return ResponseEntity.ok(userService.findUserById(userId));
    }

    @GetMapping("{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDTO> getUserById(@PathVariable("id") UUID id) {
        log.info("Get user by id request received on /users/{} endpoint", id);
        return ResponseEntity.ok(userService.findUserById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<UserDTO> createUser(
            @Valid @RequestBody UserDTO userDTO) {
        log.info("Create user request received on /users endpoint with data: {}", userDTO);
        UserDTO createdUser = userService.createUser(userDTO);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("{id}")
                .buildAndExpand(userDTO.getId())
                .toUri();

        return ResponseEntity.status(HttpStatus.CREATED)
                .location(location)
                .body(createdUser);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        log.info("Delete user request received on /users/{} endpoint", id);
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/change-name")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<UserDTO> changeName(
            @PathVariable UUID id,
            @Valid @RequestBody String name) {
        log.info("Update password request received on /users/{}/change-password endpoint", id);
        return ResponseEntity.ok(userService.updateName(id, name));
    }

}
