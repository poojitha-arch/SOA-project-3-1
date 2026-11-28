package com.ps043.sensor.controller;

import com.ps043.sensor.dto.SensorReadingRequest;
import com.ps043.sensor.model.SensorData;
import com.ps043.sensor.repository.SensorDataRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sensors")
public class SensorController {

    private final SensorDataRepository repository;

    public SensorController(SensorDataRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<SensorData> addReading(
            @Valid @RequestBody SensorReadingRequest request) {

        SensorData data = new SensorData(
                request.getFieldId(),
                request.getSensorId(),
                request.getSoilMoisture(),
                request.getTemperature(),
                request.getHumidity()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(repository.save(data));
    }

    @GetMapping
    public List<SensorData> getAll() {
        return repository.findAll();
    }

    @GetMapping("/field/{fieldId}")
    public List<SensorData> getByField(
            @PathVariable String fieldId) {

        return repository.findByFieldIdOrderByRecordedAtDesc(fieldId);
    }

    @GetMapping("/field/{fieldId}/latest")
    public ResponseEntity<?> getLatest(
            @PathVariable String fieldId) {

        return repository
                .findFirstByFieldIdOrderByRecordedAtDesc(fieldId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(
                    ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(Map.of(
                            "error",
                            "No sensor data found for field " + fieldId
                        ))
                );
    }
}