package com.ps043.irrigation.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import com.ps043.irrigation.config.FeignConfig;

@FeignClient(
        name = "MONITORING-SERVICE",
        configuration = FeignConfig.class
)
public interface MonitoringClient {

    @PostMapping("/api/monitoring/field/{fieldId}/evaluate")
    CropHealthResponse evaluate(
            @PathVariable("fieldId") String fieldId
    );

    @GetMapping("/api/monitoring/field/{fieldId}")
    CropHealthResponse getLatest(
            @PathVariable("fieldId") String fieldId
    );

    class CropHealthResponse {

        public Long id;
        public String fieldId;
        public double healthScore;
        public String healthStatus;
        public String recommendation;
    }
}