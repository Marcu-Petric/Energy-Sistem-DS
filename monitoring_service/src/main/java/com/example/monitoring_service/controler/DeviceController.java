package com.example.monitoring_service.controler;

import com.example.monitoring_service.entity.DeviceEntity;
import com.example.monitoring_service.entity.dto.DeviceCreateDTO;
import com.example.monitoring_service.entity.dto.DeviceNameUpdateDTO;
import com.example.monitoring_service.entity.dto.DeviceUpdateDTO;
import com.example.monitoring_service.service.DeviceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/monitoring")
@RequiredArgsConstructor
@Validated
@Slf4j
public class DeviceController {

    private final DeviceService deviceService;

    @GetMapping("/device")
    public ResponseEntity<List<String>> getAllDevices() {
        log.info("Get all devices request received");
        return ResponseEntity.ok(deviceService.getAllSerial());
    }

    @PostMapping("/device")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<DeviceCreateDTO> createDevice(
            @Valid @RequestBody DeviceCreateDTO deviceCreateDTO) {
        log.info("Create device request received for /devices/{}", deviceCreateDTO.getSerial());
        var createdDevice = deviceService.create(deviceCreateDTO);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdDevice);
    }

    @DeleteMapping("/device/{serial}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<Void> deleteDevice(@PathVariable String serial) {
        log.info("Delete device request received for serial {}", serial);
        deviceService.deleteBySerial(serial);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/device/{serial}/name")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<DeviceEntity> updateDeviceName(
            @PathVariable String serial,
            @Valid @RequestBody DeviceNameUpdateDTO deviceNameUpdateDTO) {
        log.info("Update device name request received for serial {} to {}", serial, deviceNameUpdateDTO.getName());
        DeviceEntity updatedDevice = deviceService.updateName(serial, deviceNameUpdateDTO);
        return ResponseEntity.ok(updatedDevice);
    }
}
