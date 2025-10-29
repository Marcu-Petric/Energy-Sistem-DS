package com.example.device_management.controller;

import com.example.device_management.model.dtos.*;
import com.example.device_management.service.DeviceService;
import com.example.device_management.service.UserService;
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
@RequestMapping("/devices")
@RequiredArgsConstructor
@Validated
@Slf4j
public class DeviceController {

    private final DeviceService deviceService;
    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<DeviceDTO>> getDevices() {
        log.info("Get all devices request received on /devices endpoint");
        return ResponseEntity.ok(deviceService.getAllDevices());
    }

    @GetMapping("{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DeviceDTO> getDeviceById(@PathVariable UUID id) {
        log.info("Get device by id request received on /devices/{} endpoint", id);
        return ResponseEntity.ok(deviceService.findDeviceById(id));
    }

    @GetMapping("/user/me")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<List<DeviceDTO>> getDevicesByCurrentUser(
            HttpServletRequest request) {
        String userIdStr = request.getHeader("X-User-ID");
        String username = request.getHeader("X-Username");
        UUID userId = UUID.fromString(userIdStr);
        log.info("Get devices by current user request received '{}' (ID: {})", username, userId);
        return ResponseEntity.ok(deviceService.getDevicesByUser(userId));
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<DeviceDTO>> getDevicesByUser(
            @PathVariable UUID userId) {
        log.info("Get devices by user request received on /devices/user/{} endpoint", userId);
        return ResponseEntity.ok(deviceService.getDevicesByUser(userId));
    }

    @PostMapping("/user")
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

    @PostMapping("/my-device")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<DeviceDTO> createMyDevice(
            @Valid @RequestBody DeviceCreateDTO deviceCreateDTO,
            HttpServletRequest request) {
        
        String userIdStr = request.getHeader("X-User-ID");
        String username = request.getHeader("X-Username");
        UUID currentUserId = UUID.fromString(userIdStr);

        log.info("USER '{}' (ID: {}) is creating device for themselves: {}", 
                 username, currentUserId, deviceCreateDTO);

        DeviceDTO device = deviceService.createDeviceForUser(deviceCreateDTO, currentUserId);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/../{id}")
                .buildAndExpand(device.getId())
                .toUri();

        return ResponseEntity.status(HttpStatus.CREATED)
                .location(location)
                .body(device);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DeviceDTO> createDevice(
            @Valid @RequestBody DeviceInfoDTO deviceInfoDTO) {
        log.info("Create device request received on /devices endpoint with data: {}", deviceInfoDTO);

        DeviceDTO device = deviceService.createDevice(deviceInfoDTO);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(device.getId())
                .toUri();

        return ResponseEntity.status(HttpStatus.CREATED)
                .location(location)
                .body(device);
    }

    @DeleteMapping("/my-device/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<Void> deleteMyDevice(
            @PathVariable UUID id,
            HttpServletRequest request) {
        
        String userIdStr = request.getHeader("X-User-ID");
        String username = request.getHeader("X-Username");
        UUID currentUserId = UUID.fromString(userIdStr);
        
        log.info("USER '{}' (ID: {}) is deleting their device with id: {}", username, currentUserId, id);
        deviceService.deleteMyDevice(id, currentUserId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteDevice(@PathVariable UUID id) {
        log.info("ADMIN deleting device with id: {}", id);
        deviceService.deleteDevice(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/my-device/{id}/max-consumption")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<DeviceDTO> updateMyDeviceMaxConsumption(
            @PathVariable UUID id,
            @Valid @RequestBody MaxConsumptionDTO maxConsumption,
            HttpServletRequest request) {
        
        String userIdStr = request.getHeader("X-User-ID");
        String username = request.getHeader("X-Username");
        UUID currentUserId = UUID.fromString(userIdStr);
        
        log.info("USER '{}' (ID: {}) is updating max consumption for their device {} to {}", 
                 username, currentUserId, id, maxConsumption.getMaximumConsumption());
        return ResponseEntity.ok(deviceService.updateMyDeviceMaxConsumption(id, currentUserId, maxConsumption));
    }

    @PatchMapping("/{id}/max-consumption")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DeviceDTO> updateMaxConsumption(
            @PathVariable UUID id,
            @Valid @RequestBody MaxConsumptionDTO maxConsumption) {
        log.info("ADMIN updating max consumption for device {} to {}", id, maxConsumption.getMaximumConsumption());
        return ResponseEntity.ok(deviceService.updateMaxConsumption(id, maxConsumption));
    }


}
