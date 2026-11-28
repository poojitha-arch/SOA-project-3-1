package com.ps043.monitoring.service;

import com.ps043.monitoring.client.SensorClient;
import com.ps043.monitoring.model.CropHealth;
import com.ps043.monitoring.repository.CropHealthRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CropHealthService {

    private final SensorClient sensorClient;

    private final CropHealthRepository repository;

    public CropHealthService(
            SensorClient sensorClient,
            CropHealthRepository repository) {

        this.sensorClient = sensorClient;
        this.repository = repository;
    }

    public CropHealth evaluateField(String fieldId) {

        SensorClient.SensorDataResponse reading =
                sensorClient.getLatestReading(fieldId);

        double score = 100.0;

        StringBuilder recommendation =
                new StringBuilder();

        // Soil moisture
        if (reading.soilMoisture < 30) {

            score -= 35;

            recommendation.append(
                    "Soil moisture critically low, " +
                    "irrigation needed urgently. "
            );

        } else if (reading.soilMoisture < 40) {

            score -= 15;

            recommendation.append(
                    "Soil moisture below ideal range, " +
                    "consider irrigation. "
            );

        } else if (reading.soilMoisture > 75) {

            score -= 20;

            recommendation.append(
                    "Soil moisture too high, " +
                    "risk of root rot. "
            );
        }

        // Temperature
        if (reading.temperature > 38) {

            score -= 25;

            recommendation.append(
                    "Heat stress risk, " +
                    "temperature very high. "
            );

        } else if (reading.temperature < 10) {

            score -= 25;

            recommendation.append(
                    "Cold stress risk, " +
                    "temperature very low. "
            );
        }

        // Humidity
        if (reading.humidity < 25) {

            score -= 10;

            recommendation.append(
                    "Low humidity may increase " +
                    "crop water loss. "
            );

        } else if (reading.humidity > 85) {

            score -= 10;

            recommendation.append(
                    "High humidity increases " +
                    "fungal disease risk. "
            );
        }

        // Keep score between 0 and 100
        score = Math.max(
                0,
                Math.min(100, score)
        );

        String status;

        if (score >= 75) {

            status = "HEALTHY";

            if (recommendation.isEmpty()) {

                recommendation.append(
                        "Conditions are optimal."
                );
            }

        } else if (score >= 45) {

            status = "STRESSED";

        } else {

            status = "CRITICAL";
        }

        CropHealth health =
                new CropHealth(
                        fieldId,
                        score,
                        status,
                        recommendation.toString().trim()
                );

        return repository.save(health);
    }

    public List<CropHealth> getHistory(
            String fieldId) {

        return repository
                .findByFieldIdOrderByEvaluatedAtDesc(
                        fieldId
                );
    }

    public Optional<CropHealth> getLatest(
            String fieldId) {

        return repository
                .findFirstByFieldIdOrderByEvaluatedAtDesc(
                        fieldId
                );
    }
}