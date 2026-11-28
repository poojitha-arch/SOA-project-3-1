package com.ps043.irrigation.service;

import com.ps043.irrigation.client.MonitoringClient;
import com.ps043.irrigation.model.IrrigationLog;
import com.ps043.irrigation.repository.IrrigationLogRepository;

import org.springframework.stereotype.Service;

@Service
public class IrrigationService {

    private final MonitoringClient monitoringClient;
    private final IrrigationLogRepository repository;

    public IrrigationService(
            MonitoringClient monitoringClient,
            IrrigationLogRepository repository) {

        this.monitoringClient = monitoringClient;
        this.repository = repository;
    }

    public IrrigationLog triggerDecision(String fieldId) {

        MonitoringClient.CropHealthResponse health =
                monitoringClient.evaluate(fieldId);

        String action;
        String reason;

        if ("CRITICAL".equals(health.healthStatus)
                || health.healthScore < 45) {

            action = "ON";

            reason =
                    "Crop health critical (score="
                    + health.healthScore
                    + "). "
                    + health.recommendation;

        } else if (
                "STRESSED".equals(health.healthStatus)
                && health.recommendation != null
                && health.recommendation
                        .toLowerCase()
                        .contains("irrigation")) {

            action = "ON";

            reason =
                    "Crop stressed and soil moisture "
                    + "recommendation triggered. "
                    + health.recommendation;

        } else {

            action = "OFF";

            reason =
                    "Crop health acceptable (score="
                    + health.healthScore
                    + "). No irrigation needed.";
        }

        IrrigationLog log =
                new IrrigationLog(
                        fieldId,
                        action,
                        reason
                );

        return repository.save(log);
    }

    public java.util.Optional<IrrigationLog>
    getStatus(String fieldId) {

        return repository
                .findFirstByFieldIdOrderByTriggeredAtDesc(
                        fieldId
                );
    }

    public java.util.List<IrrigationLog>
    getHistory(String fieldId) {

        return repository
                .findByFieldIdOrderByTriggeredAtDesc(
                        fieldId
                );
    }
}