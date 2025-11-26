package com.example.device_management.service;

import com.example.device_management.model.dtos.UserDeleteDTO;
import com.example.device_management.repository.DeviceRepository;
import com.example.device_management.repository.UserRepository;
import com.example.device_management.service.DeviceSyncPublisher;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserDeleteListener {

    private final UserRepository userRepository;
    private final DeviceRepository deviceRepository;
    private final DeviceSyncPublisher deviceSyncPublisher;

    @RabbitListener(queues = "${app.queue.synchronization.device-management.delete.name}")
    public void handleUserDelete(UserDeleteDTO userDeleteDTO) {
        log.info("Received user delete request for username: {}", userDeleteDTO.getUsername());
        
        deleteUserAndDevices(userDeleteDTO.getUsername());
        
        log.info("Successfully deleted user with username: {} and all their devices", userDeleteDTO.getUsername());
    }

    @Transactional
    public void deleteUserAndDevices(String username) {
        List<com.example.device_management.model.DeviceEntity> devices = deviceRepository.findByUsername(username);
        
        for (com.example.device_management.model.DeviceEntity device : devices) {
            deviceSyncPublisher.publishDeviceDelete(device.getSerial());
            deviceRepository.delete(device);
            log.debug("Deleted device with serial: {} for user: {}", device.getSerial(), username);
        }
        
        log.debug("Deleted {} devices for user: {}", devices.size(), username);
        
        userRepository.findByUsername(username)
                .ifPresentOrElse(
                        user -> {
                            userRepository.delete(user);
                            log.debug("Deleted user with username: {}", username);
                        },
                        () -> log.warn("User with username {} does not exist in device_management. Ignoring user delete.", 
                                username)
                );
    }
}

