package com.example.monitoring_service.repository;

import com.example.monitoring_service.entity.MeasurementEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface MeasurementRepository extends JpaRepository<MeasurementEntity, UUID> {
    
    List<MeasurementEntity> findBySerialOrderByTimestampDesc(String serial);
    
    /**
     * Finds measurements for a serial within a date range.
     * Best Practice: Database-level filtering is more efficient than in-memory filtering.
     * 
     * @param serial Device serial number
     * @param startDate Start of date range (inclusive)
     * @param endDate End of date range (exclusive - use end of day + 1 second)
     * @return List of measurements ordered by timestamp descending
     */
    @Query("SELECT m FROM MeasurementEntity m WHERE m.serial = :serial " +
           "AND m.timestamp >= :startDate AND m.timestamp < :endDate " +
           "ORDER BY m.timestamp ASC")
    List<MeasurementEntity> findBySerialAndTimestampBetween(
            @Param("serial") String serial,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate
    );

    void deleteBySerial(String serial);
}

