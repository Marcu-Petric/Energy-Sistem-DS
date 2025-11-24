package com.example.monitoring_service.service;

import com.example.monitoring_service.entity.MeasurementEntity;
import com.example.monitoring_service.entity.dto.SensorReadingDTO;
import com.example.monitoring_service.repository.DeviceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class SensorConsumer {

    private final MeasurementService measurementService;
    private final DeviceRepository deviceRepository;

    private final Map<String, AggregatedData> aggregations = new ConcurrentHashMap<>();

    @RabbitListener(queues = "${app.queue.name}")
    public void consumeSensorReading(SensorReadingDTO sensorReading) {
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
            aggregations.remove(serial);
            
        } catch (Exception e) {
            log.error("Failed to store aggregated measurement for serial {}: {}", 
                    serial, e.getMessage());
        }
    }


    private record AggregatedData(double sum, int count, Instant timestamp) {}
}
