package com.ps043.monitoring.client;

import com.ps043.monitoring.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.LocalDateTime;

@FeignClient(
        name = "SENSOR-SERVICE",
        configuration = FeignConfig.class
)
public interface SensorClient {

    @GetMapping("/api/sensors/field/{fieldId}/latest")
    SensorDataResponse getLatestReading(
            @PathVariable("fieldId") String fieldId
    );

    class SensorDataResponse {

        public Long id;
        public String fieldId;
        public String sensorId;
        public double soilMoisture;
        public double temperature;
        public double humidity;
        public LocalDateTime recordedAt;
    }
}