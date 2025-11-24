package com.example.monitoring_service.controler;

import com.example.monitoring_service.entity.dto.MeasurementDTO;
import com.example.monitoring_service.service.MeasurementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/monitoring/measurements")
@RequiredArgsConstructor
@Slf4j
public class MeasurementController {

    private final MeasurementService measurementService;

    @GetMapping("/{serial}/range")
    public ResponseEntity<List<MeasurementDTO>> getMeasurementsBySerialAndDateRange(
            @PathVariable String serial,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        if (endDate == null) {
            endDate = LocalDate.now();
        }
        if (startDate == null) {
            startDate = endDate.minusDays(1);
        }
        
        log.info("Get measurements request received for serial {} from {} to {}", serial, startDate, endDate);
        List<MeasurementDTO> measurements = measurementService.getMeasurementsBySerialAndDateRange(
                serial, startDate, endDate);
        return ResponseEntity.ok(measurements);
    }
}

