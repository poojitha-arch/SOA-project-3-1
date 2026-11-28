package com.ps043.monitoring.controller;

import com.ps043.monitoring.model.CropHealth;
import com.ps043.monitoring.service.CropHealthService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/monitoring")
public class CropHealthController {

    private final CropHealthService cropHealthService;

    public CropHealthController(
            CropHealthService cropHealthService) {

        this.cropHealthService = cropHealthService;
    }

    @PostMapping("/field/{fieldId}/evaluate")
    public ResponseEntity<?> evaluate(
            @PathVariable String fieldId) {

        try {

            CropHealth health =
                    cropHealthService.evaluateField(fieldId);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(health);

        } catch (Exception e) {

            return ResponseEntity
                    .status(HttpStatus.BAD_GATEWAY)
                    .body(
                        Map.of(
                            "error",
                            "Could not fetch sensor data for field "
                                    + fieldId
                        )
                    );
        }
    }

    @GetMapping("/field/{fieldId}")
    public ResponseEntity<?> getLatest(
            @PathVariable String fieldId) {

        return cropHealthService
                .getLatest(fieldId)

                .<ResponseEntity<?>>map(
                        ResponseEntity::ok
                )

                .orElse(
                    ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(
                            Map.of(
                                "error",
                                "No health evaluation found for field "
                                        + fieldId
                            )
                        )
                );
    }

    @GetMapping("/field/{fieldId}/history")
    public List<CropHealth> getHistory(
            @PathVariable String fieldId) {

        return cropHealthService
                .getHistory(fieldId);
    }
}