package com.ps043.sensor.controller;


import com.ps043.sensor.dto.SensorReadingRequest;
import com.ps043.sensor.model.SensorData;
import com.ps043.sensor.repository.SensorDataRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SensorControllerTest {

    @Mock
    private SensorDataRepository repository;

    @InjectMocks
    private SensorController sensorController;

    private SensorData sensorData;

    @BeforeEach
    void setUp() {
        sensorData = new SensorData(
            "FIELD101",
            "SENSOR101",
            35.5,
            28.4,
            65.0
        );
    }

    @Test
    void addReadingSuccess() {
        SensorReadingRequest request = new SensorReadingRequest();
        request.setFieldId("FIELD101");
        request.setSensorId("SENSOR101");
        request.setSoilMoisture(35.5);
        request.setTemperature(28.4);
        request.setHumidity(65.0);

        when(repository.save(any(SensorData.class)))
            .thenReturn(sensorData);

        ResponseEntity<SensorData> response =
            sensorController.addReading(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("FIELD101", response.getBody().getFieldId());

        verify(repository, times(1)).save(any(SensorData.class));
    }

    @Test
    void getAllSuccess() {
        when(repository.findAll())
            .thenReturn(List.of(sensorData));

        List<SensorData> response = sensorController.getAll();

        assertEquals(1, response.size());
        assertEquals("FIELD101", response.get(0).getFieldId());

        verify(repository, times(1)).findAll();
    }

    @Test
    void getByFieldSuccess() {
        when(repository.findByFieldIdOrderByRecordedAtDesc("FIELD101"))
            .thenReturn(List.of(sensorData));

        List<SensorData> response =
            sensorController.getByField("FIELD101");

        assertEquals(1, response.size());
        assertEquals("SENSOR101", response.get(0).getSensorId());

        verify(repository)
            .findByFieldIdOrderByRecordedAtDesc("FIELD101");
    }

    @Test
    void getLatestNotFound() {
        when(repository.findFirstByFieldIdOrderByRecordedAtDesc("FIELD999"))
            .thenReturn(Optional.empty());

        ResponseEntity<?> response =
            sensorController.getLatest("FIELD999");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());

        verify(repository)
            .findFirstByFieldIdOrderByRecordedAtDesc("FIELD999");
    }
}
