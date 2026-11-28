package com.ps043.monitoring.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "crop_health")
public class CropHealth {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fieldId;

    private double healthScore;

    @Column(nullable = false)
    private String healthStatus;

    @Column(length = 500)
    private String recommendation;

    @Column(nullable = false)
    private LocalDateTime evaluatedAt;

    public CropHealth() {
    }

    public CropHealth(
            String fieldId,
            double healthScore,
            String healthStatus,
            String recommendation) {

        this.fieldId = fieldId;
        this.healthScore = healthScore;
        this.healthStatus = healthStatus;
        this.recommendation = recommendation;
        this.evaluatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getFieldId() {
        return fieldId;
    }

    public void setFieldId(String fieldId) {
        this.fieldId = fieldId;
    }

    public double getHealthScore() {
        return healthScore;
    }

    public void setHealthScore(double healthScore) {
        this.healthScore = healthScore;
    }

    public String getHealthStatus() {
        return healthStatus;
    }

    public void setHealthStatus(String healthStatus) {
        this.healthStatus = healthStatus;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }

    public LocalDateTime getEvaluatedAt() {
        return evaluatedAt;
    }

    public void setEvaluatedAt(LocalDateTime evaluatedAt) {
        this.evaluatedAt = evaluatedAt;
    }
}