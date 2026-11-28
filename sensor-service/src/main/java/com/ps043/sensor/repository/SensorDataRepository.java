package com.ps043.sensor.repository;

import com.ps043.sensor.model.SensorData;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SensorDataRepository extends JpaRepository<SensorData, Long> {

    List<SensorData> findByFieldIdOrderByRecordedAtDesc(String fieldId);

    Optional<SensorData> findFirstByFieldIdOrderByRecordedAtDesc(String fieldId);
}