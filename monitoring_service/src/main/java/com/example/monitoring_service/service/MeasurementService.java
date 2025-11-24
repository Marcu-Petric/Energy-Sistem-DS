package com.example.monitoring_service.service;

import com.example.monitoring_service.entity.MeasurementEntity;
import com.example.monitoring_service.entity.dto.MeasurementDTO;
import com.example.monitoring_service.repository.MeasurementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MeasurementService {

    private final MeasurementRepository measurementRepository;

    @Transactional
    public MeasurementEntity save(MeasurementEntity entity) {
        log.debug("Saving measurement entity: {}", entity);
        return measurementRepository.save(entity);
    }

    public List<MeasurementDTO> getMeasurementsBySerialAndDateRange(
            String serial, 
            LocalDate startDate, 
            LocalDate endDate) {
        log.debug("Getting measurements for serial {} from {} to {} (UTC)", serial, startDate, endDate);

        Instant startInstant = startDate.atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant endInstant = endDate.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        
        return measurementRepository.findBySerialAndTimestampBetween(serial, startInstant, endInstant)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    private MeasurementDTO toDTO(MeasurementEntity entity) {
        return new MeasurementDTO(
                entity.getId(),
                entity.getSerial(),
                entity.getValue(),
                entity.getTimestamp()
        );
    }
}

