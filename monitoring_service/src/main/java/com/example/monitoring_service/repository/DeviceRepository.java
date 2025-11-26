package com.example.monitoring_service.repository;

import com.example.monitoring_service.entity.DeviceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DeviceRepository extends JpaRepository<DeviceEntity, UUID> {
    Optional<DeviceEntity> findBySerial(String serial);
    boolean existsBySerial(String serial);
    void deleteBySerial(String serial);
}

