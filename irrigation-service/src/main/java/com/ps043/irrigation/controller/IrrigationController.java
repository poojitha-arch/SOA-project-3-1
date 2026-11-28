package com.ps043.irrigation.controller;

import com.ps043.irrigation.model.IrrigationLog;
import com.ps043.irrigation.service.IrrigationService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/irrigation")
public class IrrigationController {

    private final IrrigationService irrigationService;

    public IrrigationController(
            IrrigationService irrigationService) {

        this.irrigationService = irrigationService;
    }

    @PostMapping("/field/{fieldId}/trigger")
    public ResponseEntity<?> trigger(
            @PathVariable String fieldId) {

        try {

            IrrigationLog log =
                    irrigationService.triggerDecision(fieldId);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(log);

        } catch (Exception e) {

            return ResponseEntity
                    .status(HttpStatus.BAD_GATEWAY)
                    .body(
                        Map.of(
                            "error",
                            "Could not evaluate field "
                            + fieldId
                            + " via monitoring-service"
                        )
                    );
        }
    }

    @GetMapping("/field/{fieldId}/status")
    public ResponseEntity<?> getStatus(
            @PathVariable String fieldId) {

        return irrigationService
                .getStatus(fieldId)
                .<ResponseEntity<?>>map(
                        ResponseEntity::ok
                )
                .orElse(
                    ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(
                            Map.of(
                                "error",
                                "No irrigation action found for field "
                                + fieldId
                            )
                        )
                );
    }

    @GetMapping("/field/{fieldId}/history")
    public List<IrrigationLog> getHistory(
            @PathVariable String fieldId) {

        return irrigationService
                .getHistory(fieldId);
    }
}