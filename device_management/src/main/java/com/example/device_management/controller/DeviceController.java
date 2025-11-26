package com.example.device_management.controller;

import com.example.device_management.model.dtos.*;
import com.example.device_management.service.DeviceService;
import com.example.device_management.service.UserService;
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
@RequestMapping("/devices")
@RequiredArgsConstructor
@Validated
@Slf4j
@Tag(name = "Device Management", description = "API endpoints for managing medical monitoring devices")
public class DeviceController {

    private final DeviceService deviceService;
    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all devices", description = "Retrieves a list of all devices in the system. Admin only.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list of devices"),
            @ApiResponse(responseCode = "403", description = "Access denied - Admin role required")
    })
    public ResponseEntity<List<DeviceDTO>> getDevices() {
        log.info("Get all devices request received on /devices endpoint");
        return ResponseEntity.ok(deviceService.getAllDevices());
    }

    @GetMapping("{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get device by ID", description = "Retrieves a specific device by its ID. Admin only.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved device"),
            @ApiResponse(responseCode = "403", description = "Access denied - Admin role required"),
            @ApiResponse(responseCode = "404", description = "Device not found")
    })
    public ResponseEntity<DeviceDTO> getDeviceById(@PathVariable UUID id) {
        log.info("Get device by id request received on /devices/{} endpoint", id);
        return ResponseEntity.ok(deviceService.findDeviceById(id));
    }

    @GetMapping("/user/me")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @Operation(summary = "Get current user's devices", description = "Retrieves all devices belonging to the currently authenticated user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved user's devices"),
            @ApiResponse(responseCode = "401", description = "User not authenticated")
    })
    public ResponseEntity<List<DeviceDTO>> getDevicesByCurrentUser(
            HttpServletRequest request) {
        String username = request.getHeader("X-Username");
        log.info("Get devices by current user request received '{}'", username);
        return ResponseEntity.ok(deviceService.getDevicesByUser(username));
    }

    @GetMapping("/user/{username}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get devices by username", description = "Retrieves all devices belonging to a specific user. Admin only.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved devices for user"),
            @ApiResponse(responseCode = "403", description = "Access denied - Admin role required")
    })
    public ResponseEntity<List<DeviceDTO>> getDevicesByUser(
            @PathVariable String username) {
        log.info("Get devices by user request received on /devices/user/{} endpoint", username);
        return ResponseEntity.ok(deviceService.getDevicesByUser(username));
    }

    @PostMapping("/user")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Create user in device management", description = "Creates a user record in device management service. Used during registration.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User successfully created in device management"),
            @ApiResponse(responseCode = "400", description = "Invalid user data")
    })
    public ResponseEntity<UserDTO> createUser(
            @Valid @RequestBody UserDTO userDTO) {
        log.info("Create user request received on /users endpoint with data: {}", userDTO);
        UserDTO createdUser = userService.createUser(userDTO);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{username}")
                .buildAndExpand(createdUser.getUsername())
                .toUri();

        return ResponseEntity.status(HttpStatus.CREATED)
                .location(location)
                .body(createdUser);
    }

    @PostMapping("/my-device")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @Operation(summary = "Create device for current user", description = "Creates a new device for the currently authenticated user. Username is automatically extracted from JWT token.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Device successfully created"),
            @ApiResponse(responseCode = "400", description = "Invalid device data"),
            @ApiResponse(responseCode = "401", description = "User not authenticated")
    })
    public ResponseEntity<DeviceDTO> createMyDevice(
            @Valid @RequestBody DeviceCreateDTO deviceCreateDTO,
            HttpServletRequest request) {

        String username = request.getHeader("X-Username");

        log.info("USER '{}' is creating device for themselves: {}",
                username, deviceCreateDTO);

        DeviceDTO device = deviceService.createDeviceForUser(deviceCreateDTO, username);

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
    @Operation(summary = "Create device for any user", description = "Creates a device for a specified user. Admin only. Requires userId in request body.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Device successfully created"),
            @ApiResponse(responseCode = "400", description = "Invalid device data"),
            @ApiResponse(responseCode = "403", description = "Access denied - Admin role required")
    })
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
    @Operation(summary = "Delete own device", description = "Deletes a device owned by the currently authenticated user. Ownership is verified by device ID and username.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Device successfully deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied - Device does not belong to user"),
            @ApiResponse(responseCode = "404", description = "Device not found")
    })
    public ResponseEntity<Void> deleteMyDevice(
            @PathVariable UUID id,
            HttpServletRequest request) {

        String username = request.getHeader("X-Username");

        log.info("USER '{}' is deleting their device with id: {}", username, id);
        deviceService.deleteMyDevice(id, username);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete device by ID", description = "Deletes a device by its ID. Admin only.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Device successfully deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied - Admin role required"),
            @ApiResponse(responseCode = "404", description = "Device not found")
    })
    public ResponseEntity<Void> deleteDevice(@PathVariable UUID id) {
        log.info("ADMIN deleting device with id: {}", id);
        deviceService.deleteDevice(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/my-device/{id}/max-consumption")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @Operation(summary = "Update own device max consumption", description = "Updates the maximum consumption of a device owned by the currently authenticated user. Ownership is verified.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Device max consumption successfully updated"),
            @ApiResponse(responseCode = "400", description = "Invalid consumption data"),
            @ApiResponse(responseCode = "403", description = "Access denied - Device does not belong to user"),
            @ApiResponse(responseCode = "404", description = "Device not found")
    })
    public ResponseEntity<DeviceDTO> updateMyDeviceMaxConsumption(
            @PathVariable UUID id,
            @Valid @RequestBody MaxConsumptionDTO maxConsumption,
            HttpServletRequest request) {

        String username = request.getHeader("X-Username");

        log.info("USER '{}' is updating max consumption for their device {} to {}",
                username, id, maxConsumption.getMaximumConsumption());
        return ResponseEntity.ok(deviceService.updateMyDeviceMaxConsumption(id, username, maxConsumption));
    }

    @PatchMapping("/my-device/serial/{serial}/max-consumption")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @Operation(summary = "Update own device max consumption by serial", description = "Updates the max consumption of a device owned by the current user, identified by serial.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Device max consumption successfully updated"),
            @ApiResponse(responseCode = "400", description = "Invalid consumption data"),
            @ApiResponse(responseCode = "403", description = "Access denied - Device does not belong to user"),
            @ApiResponse(responseCode = "404", description = "Device not found")
    })
    public ResponseEntity<DeviceDTO> updateMyDeviceMaxConsumptionBySerial(
            @PathVariable String serial,
            @Valid @RequestBody MaxConsumptionDTO maxConsumption,
            HttpServletRequest request) {

        String username = request.getHeader("X-Username");

        log.info("USER '{}' is updating max consumption for their device with serial {} to {}",
                username, serial, maxConsumption.getMaximumConsumption());
        return ResponseEntity.ok(deviceService.updateMyDeviceMaxConsumptionBySerial(serial, username, maxConsumption));
    }

    @PatchMapping("/{id}/max-consumption")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update device max consumption", description = "Updates the maximum consumption of a device by its ID. Admin only.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Device max consumption successfully updated"),
            @ApiResponse(responseCode = "400", description = "Invalid consumption data"),
            @ApiResponse(responseCode = "403", description = "Access denied - Admin role required"),
            @ApiResponse(responseCode = "404", description = "Device not found")
    })
    public ResponseEntity<DeviceDTO> updateMaxConsumption(
            @PathVariable UUID id,
            @Valid @RequestBody MaxConsumptionDTO maxConsumption) {
        log.info("ADMIN updating max consumption for device {} to {}", id, maxConsumption.getMaximumConsumption());
        return ResponseEntity.ok(deviceService.updateMaxConsumption(id, maxConsumption));
    }

    @PatchMapping("/serial/{serial}/max-consumption")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update device max consumption by serial", description = "Updates the maximum consumption of a device by its serial. Admin only.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Device max consumption successfully updated"),
            @ApiResponse(responseCode = "400", description = "Invalid consumption data"),
            @ApiResponse(responseCode = "403", description = "Access denied - Admin role required"),
            @ApiResponse(responseCode = "404", description = "Device not found")
    })
    public ResponseEntity<DeviceDTO> updateMaxConsumptionBySerial(
            @PathVariable String serial,
            @Valid @RequestBody MaxConsumptionDTO maxConsumption) {
        log.info("ADMIN updating max consumption for device with serial {} to {}", serial, maxConsumption.getMaximumConsumption());
        return ResponseEntity.ok(deviceService.updateMaxConsumptionBySerial(serial, maxConsumption));
    }


}
