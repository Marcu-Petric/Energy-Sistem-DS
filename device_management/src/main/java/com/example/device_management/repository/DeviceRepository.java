package com.example.device_management.repository;

import com.example.device_management.model.DeviceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DeviceRepository extends JpaRepository<DeviceEntity, UUID> {

    List<DeviceEntity> findByUsername(String username);

    Optional<DeviceEntity> findByIdAndUsername(UUID id, String username);

    Optional<DeviceEntity> findBySerial(String serial);

    Optional<DeviceEntity> findBySerialAndUsername(String serial, String username);
}
