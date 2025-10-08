package com.example.user_management.controller;

import com.example.user_management.model.UserEntity;
import com.example.user_management.model.dtos.ChangePasswordDTO;
import com.example.user_management.model.dtos.UserDTO;
import com.example.user_management.model.dtos.UserInfoDTO;
import com.example.user_management.repository.UserRepository;
import com.example.user_management.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<List<UserDTO>> getUsers() {
        log.info("Get all users request received on /users endpoint");
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable("id") UUID id) {
        log.info("Get user by id request received on /users/{} endpoint", id);
        return ResponseEntity.ok(userService.findUserById(id));
    }

    @PostMapping
    public ResponseEntity<UserDTO> createUser(
            @Valid @RequestBody UserInfoDTO userInfoDTO) {
        log.info("Create user request received on /users endpoint with data: {}", userInfoDTO.getUsername());

        UserDTO userDTO = userService.registerUser(userInfoDTO);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("{id}")
                .buildAndExpand(userDTO.getId())
                .toUri();

        return ResponseEntity.status(HttpStatus.CREATED)
                .location(location)
                .body(userDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        log.info("Delete user request received on /users/{} endpoint", id);
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/change-password")
    public ResponseEntity<UserDTO> changePassword(
            @PathVariable UUID id,
            @Valid @RequestBody ChangePasswordDTO changePasswordDTO) {
        log.info("Update password request received on /users/{}/change-password endpoint", id);
        return ResponseEntity.ok(userService.updatePassword(id, changePasswordDTO));
    }

}
