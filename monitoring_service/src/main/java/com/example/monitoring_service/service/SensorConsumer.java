package com.example.monitoring_service.service;

import com.example.monitoring_service.entity.DeviceEntity;
import com.example.monitoring_service.entity.MeasurementEntity;
import com.example.monitoring_service.entity.dto.SensorReadingDTO;
import com.example.monitoring_service.repository.DeviceRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class SensorConsumer {

    private final MeasurementService measurementService;
    private final DeviceRepository deviceRepository;
    private final NotificationPublisher notificationPublisher;

    private final Map<String, AggregatedData> aggregations = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;

    public SensorConsumer(
            MeasurementService measurementService,
            DeviceRepository deviceRepository,
            NotificationPublisher notificationPublisher
    ) {
        this.measurementService = measurementService;
        this.deviceRepository = deviceRepository;
        this.notificationPublisher = notificationPublisher;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    @RabbitListener(queues = "${app.queue.name}")
    public void consumeSensorReading(byte[] body) {
        try {
            String json = new String(body);
            SensorReadingDTO sensorReading = objectMapper.readValue(json, SensorReadingDTO.class);
            
            log.debug("Received sensor reading: serial={}, measurement={}, timestamp={}", 
                    sensorReading.getSerial(), sensorReading.getMeasurement(), sensorReading.getTimestamp());

        String serial = sensorReading.getSerial();
        Double measurement = sensorReading.getMeasurement();

        aggregations.compute(serial, (key, existing) -> {
            if (existing == null) {
                return new AggregatedData(measurement, 1, sensorReading.getTimestamp());
            } else {
                return new AggregatedData(
                        existing.sum + measurement,
                        existing.count + 1,
                        sensorReading.getTimestamp()
                );
            }
        });

        AggregatedData aggregated = aggregations.get(serial);
        log.debug("Aggregated for serial {}: sum={}, count={}", 
                serial, aggregated.sum, aggregated.count);

        if (aggregated.count >= 6) {
            storeAndReset(serial, aggregated);
        }
        } catch (Exception e) {
            log.error("Error processing sensor reading: {}", e.getMessage(), e);
        }
    }


    private void storeAndReset(String serial, AggregatedData aggregated) {
        if (!deviceRepository.existsBySerial(serial)) {
            log.warn("Device with serial {} not found in database. Skipping measurement storage. sum={}, count={}", 
                    serial, aggregated.sum, aggregated.count);
            aggregations.remove(serial);
            return;
        }

        try {
            MeasurementEntity entity = new MeasurementEntity();
            entity.setSerial(serial);
            entity.setTimestamp(aggregated.timestamp);
            entity.setValue(aggregated.sum);

            measurementService.save(entity);
            log.info("Stored aggregated measurement for serial {}: sum={}, count={}", 
                    serial, aggregated.sum, aggregated.count);
            
            checkAndNotifyOverconsumption(serial, aggregated.sum);
            
            aggregations.remove(serial);
            
        } catch (Exception e) {
            log.error("Failed to store aggregated measurement for serial {}: {}", 
                    serial, e.getMessage());
        }
    }


    private void checkAndNotifyOverconsumption(String serial, Double consumptionValue) {
        Optional<DeviceEntity> deviceOpt = deviceRepository.findBySerial(serial);
        
        if (deviceOpt.isEmpty()) {
            log.warn("Device with serial {} not found when checking overconsumption", serial);
            return;
        }
        
        DeviceEntity device = deviceOpt.get();
        Double maxConsumption = device.getMaximumConsumption();
        String username = device.getUsername();
        
        if (maxConsumption != null && consumptionValue >= maxConsumption) {
            log.warn("Device {} exceeded maximum consumption: {} >= {} for user {}", 
                    serial, consumptionValue, maxConsumption, username);
            
            notificationPublisher.publishOverconsumptionNotification(
                    username,
                    serial,
                    consumptionValue
            );
        }
    }

    private record AggregatedData(double sum, int count, Instant timestamp) {}
}
